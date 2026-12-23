package com.nalansitan.chinesepoetry.data.local.database

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File

/** Opt-in integration test. Use only the isolated package and a disposable seeded database. */
class EditionMergeTest {
    @Test fun mergeCandidateKeepsUserRecords() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assumeTrue(context.packageName.endsWith(".editiontest"))
        val version = InstrumentationRegistry.getArguments().getString("candidateVersion")?.toLongOrNull()
        assumeTrue(version != null)
        val candidate = File(context.cacheDir, "candidate.db")
        check(candidate.isFile)
        val room = PoetryDatabase.getInstance(context)
        val db = room.openHelper.writableDatabase
        fun rows(query: String) = db.query(query).use { cursor ->
            buildList {
                while (cursor.moveToNext()) add((0 until cursor.columnCount).map { cursor.getString(it) })
            }
        }
        val history = "SELECT * FROM user_activities ORDER BY id"
        val favorites = "SELECT id,created_at FROM poems WHERE is_favorite=1 ORDER BY id"
        val activities = rows(history)
        val saved = rows(favorites)
        check(activities.isNotEmpty() && saved.isNotEmpty())
        DatabaseCompatibility.patchDatabaseForRoom(candidate)
        DatabaseContentUpdater.merge(room, candidate, checkNotNull(version), context.assets)
        assertEquals(version, DatabaseContentUpdater.currentVersion(room, 0))
        assertEquals(activities, rows(history))
        assertEquals(saved, rows(favorites))
        assertEquals("222", rows("SELECT count(*) FROM poems WHERE type='guwen'").single().single())
        check(rows("PRAGMA foreign_key_check").isEmpty())
    }
}
