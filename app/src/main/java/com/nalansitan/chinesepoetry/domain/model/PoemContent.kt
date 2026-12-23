package com.nalansitan.chinesepoetry.domain.model

/** 兼容原始数据库的换行分段，以及转换器使用的竖线分段。 */
internal fun splitPoemContent(content: String): List<String> =
    content.split('|', '\n', '\r').filter { it.isNotBlank() }

internal fun List<String>.onlyPlaceholders(): Boolean =
    any { '□' in it } && all { line -> line.all { it.isWhitespace() || it in "□，。！？、；" } }

internal fun List<String>.previewText(prose: Boolean): String {
    if (onlyPlaceholders()) return "原文仅存占位符，待核对"
    if (prose || size < 2) return firstOrNull().orEmpty().markGaps()
    val separator = if (first().lastOrNull()?.isLetterOrDigit() == true) "，" else ""
    return (first() + separator + this[1]).markGaps() + if (size > 2) "…" else ""
}

private val gaps = Regex("□+")

internal fun String.markGaps(): String =
    gaps.replace(this) { if (it.value.length == 1) "〔缺〕" else "〔缺${it.value.length}字〕" }
