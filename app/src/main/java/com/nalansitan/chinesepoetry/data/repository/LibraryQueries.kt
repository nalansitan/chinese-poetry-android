package com.nalansitan.chinesepoetry.data.repository

import androidx.sqlite.db.SimpleSQLiteQuery
import com.nalansitan.chinesepoetry.domain.model.Library

internal fun collectionQuery(key: String): SimpleSQLiteQuery {
    val selection = Library.selections[key]
    val values = selection?.ids ?: when (key) {
        "lun_yu" -> Library.analects
        "mengzi" -> Library.mencius
        "chu_ci" -> Library.chuCi
        else -> emptyList()
    }
    val column = when {
        selection != null -> "id"
        key == "chu_ci" -> "section || '·' || title"
        else -> "title"
    }
    val args = mutableListOf<Any>()
    val where = when {
        selection != null -> {
            args.addAll(values)
            "type = 'guwen' AND id IN (${values.joinToString { "?" }})"
        }
        key == "chu_ci" -> "type = 'chu_ci'"
        key == "lun_yu" -> "type = 'lun_yu'"
        else -> {
            args += Library.books.getValue(key)
            "type = 'si_shu' AND chapter = ?"
        }
    }
    val order = if (values.isEmpty()) "id" else {
        args.addAll(values)
        "CASE $column " + values.indices.joinToString(" ") { "WHEN ? THEN $it" } + " ELSE ${values.size} END, id"
    }
    return SimpleSQLiteQuery("SELECT * FROM poems WHERE $where ORDER BY $order", args.toTypedArray())
}

internal fun buildSearchQuery(query: String): SimpleSQLiteQuery {
    val keywords = query.trim().split(Regex("\\s+")).filter(String::isNotBlank)
    if (keywords.isEmpty()) return SimpleSQLiteQuery("SELECT * FROM poems ORDER BY id")
    val args = mutableListOf<Any>()
    val conditions = keywords.joinToString(" AND ") { word ->
        repeat(3) { args += "%$word%" }
        val aliases = Library.aliases[word].orEmpty().joinToString("") {
            args += it
            " OR (type = 'guwen' AND title = ?)"
        }
        "(title LIKE ? OR author_name LIKE ? OR content LIKE ?$aliases)"
    }
    val score = keywords.joinToString(" + ") { word ->
        args += word
        val aliases = Library.aliases[word].orEmpty().mapIndexed { index, title ->
            args += title
            "WHEN type = 'guwen' AND title = ? THEN ${8 - index}"
        }.joinToString(" ")
        repeat(2) { args += "%$word%" }
        "CASE WHEN title = ? THEN 10 $aliases WHEN title LIKE ? THEN 3 WHEN author_name LIKE ? THEN 1 ELSE 0 END"
    }
    return SimpleSQLiteQuery("SELECT * FROM poems WHERE $conditions ORDER BY ($score) DESC, id", args.toTypedArray())
}
