package com.nalansitan.chinesepoetry.data.local.database

import androidx.test.platform.app.InstrumentationRegistry
import com.nalansitan.chinesepoetry.data.remote.DatabaseReleaseSource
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
        val archive = File(context.cacheDir, "candidate.db.gz")
        if (archive.isFile) {
            val signed = DatabaseReleaseSource(context).importCandidates().single { it.version == version }
            assertEquals(signed.archiveSize, archive.length())
            DatabasePackage.unpack(archive.inputStream(), candidate, signed.sha256)
            assertEquals(signed.databaseSize, candidate.length())
            DatabaseCompatibility.clearPatchMarker(candidate)
        }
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
        if (version == 2026122302L) {
            assertEquals("2985", rows("SELECT count(*) FROM poems WHERE instr(notes,'【缺文说明】')>0").single().single())
        }
        check(rows("PRAGMA foreign_key_check").isEmpty())
    }
}
