package com.nalansitan.chinesepoetry

import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.room.withTransaction
import kotlinx.coroutines.runBlocking
import androidx.test.platform.app.InstrumentationRegistry
import com.nalansitan.chinesepoetry.data.local.database.PoetryDatabase
import com.nalansitan.chinesepoetry.data.repository.buildSearchQuery
import com.nalansitan.chinesepoetry.data.repository.collectionQuery
import com.nalansitan.chinesepoetry.domain.model.Library
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

/** Run against a seeded copy of the official corpus, never a user's installation. */
class LibraryTest {
    @Test fun sharedActivityAcrossCollections() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val room = PoetryDatabase.getInstance(context)
        val dao = room.userActivityDao()
        val rollback = IllegalStateException("roll back test activities")
        try {
            room.withTransaction {
                fun firstId(key: String) = room.openHelper.readableDatabase.query(collectionQuery(key)).use {
                    check(it.moveToFirst())
                    it.getString(it.getColumnIndexOrThrow("id"))
                }
                val selected = firstId("selected")
                val topic = firstId("landscape")
                assertEquals(selected, topic)
                dao.deleteByPoemAndType(selected, "favorite")
                assertTrue(dao.toggleFavorite(selected))
                assertEquals(topic, dao.getByPoemAndType(topic, "favorite")?.poemId)
                dao.addToHistory(topic)
                val id = dao.getByPoemAndType(topic, "history")!!.id
                dao.addToHistory(selected)
                assertEquals(id, dao.getByPoemAndType(selected, "history")!!.id)
                throw rollback
            }
        } catch (exception: IllegalStateException) {
            if (exception !== rollback) throw exception
        }
    }

    @Test fun validateCollectionsAndRanking() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val db = PoetryDatabase.getInstance(context).openHelper.readableDatabase
        fun values(query: SimpleSQLiteQuery, column: String = "title") = db.query(query).use { cursor ->
            val index = cursor.getColumnIndexOrThrow(column)
            buildList { while (cursor.moveToNext()) add(cursor.getString(index)) }
        }
        for ((key, selection) in Library.selections) {
            assertEquals(selection.ids, values(collectionQuery(key), "id"))
        }
        assertEquals(50, Library.selections.getValue("selected").ids.distinct().size)
        val chuCi = collectionQuery("chu_ci")
        assertEquals(65, Library.chuCi.size)
        assertEquals(Library.chuCi, values(chuCi, "section").zip(values(chuCi)) { section, title -> "$section·$title" })
        assertEquals(Library.analects, values(collectionQuery("lun_yu")))
        assertEquals(Library.mencius, values(collectionQuery("mengzi")))
        assertEquals(listOf("大学·大学"), values(collectionQuery("daxue")))
        assertEquals(listOf("中庸"), values(collectionQuery("zhongyong")))
        for (key in Library.books.keys + "selected") {
            assertTrue(values(collectionQuery(key), "content").all {
                it.isNotBlank() && '□' !in it && '�' !in it
            })
        }
        for ((query, expected) in Library.aliases) {
            val titles = values(buildSearchQuery(query))
            assertEquals(query, expected, titles.filterNot { it == query }.take(expected.size))
        }
        assertEquals("兰亭集序", values(buildSearchQuery("王羲之 兰亭序")).first())
        assertEquals("前赤壁赋", values(buildSearchQuery("前赤壁赋")).first())
    }
}
