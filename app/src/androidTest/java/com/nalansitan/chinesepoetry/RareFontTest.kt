package com.nalansitan.chinesepoetry

import android.graphics.Paint
import androidx.core.content.res.ResourcesCompat
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Test

class RareFontTest {
    @Test fun coversSupplementaryCharacters() {
        val runner = InstrumentationRegistry.getInstrumentation()
        val font = checkNotNull(ResourcesCompat.getFont(runner.targetContext, R.font.rare_han))
        val bundled = Paint().apply { typeface = font }
        val system = Paint()
        val text = runner.context.assets.open("rare-han.txt").bufferedReader().use { it.readText() }
        val chars = text.codePoints().toArray().map { String(Character.toChars(it)) }
        val missing = chars.filterNot { bundled.hasGlyph(it) }
        android.util.Log.i("PoetryCoverage", "Rare Han: total=${chars.size}, system missing=${chars.count { !system.hasGlyph(it) }}, combined missing=${missing.size}")
        assertTrue("Missing supplementary glyphs: $missing", missing.none { it.length > 1 })
        assertTrue(bundled.hasGlyph("𡌴") && bundled.hasGlyph("𡏖"))
    }
}
