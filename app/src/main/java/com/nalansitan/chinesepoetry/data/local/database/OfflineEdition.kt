package com.nalansitan.chinesepoetry.data.local.database

import android.content.res.AssetManager
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONArray

/** Content revisions are independent of Room schema and download versions. */
internal object OfflineEdition {
    private const val REVISION = 2

    fun apply(db: SupportSQLiteDatabase, assets: AssetManager, refresh: Boolean = false) {
        db.execSQL("CREATE TABLE IF NOT EXISTS offline_editions (revision INTEGER PRIMARY KEY)")
        if (!refresh && db.query("SELECT 1 FROM offline_editions WHERE revision = $REVISION").use { it.moveToFirst() }) return
        if (!db.query("SELECT 1 FROM poems LIMIT 1").use { it.moveToFirst() }) return

        fun read(file: String) = assets.open(file).bufferedReader().use { JSONArray(it.readText()) }
        val works = read("guwen-v1.json")
        val fixes = read("song-ci-v1.json")
        require(works.length() == 222)
        db.beginTransaction()
        try {
            for (i in 0 until works.length()) {
                val work = works.getJSONObject(i)
                db.execSQL(
                    """INSERT INTO poems (id,type,title,author_name,dynasty,chapter,section,content)
                       SELECT ?,'guwen',?,?,?,?,?,? WHERE NOT EXISTS (SELECT 1 FROM poems WHERE id=?)""",
                    arrayOf("id","title","author","dynasty","chapter","section","content","id")
                        .map { work.getString(it) }.toTypedArray()
                )
            }
            for (i in 0 until fixes.length()) {
                val fix = fixes.getJSONObject(i)
                val original = fix.getString("original")
                val before = fix.getString("before")
                require(before in original && original.indexOf(before) == original.lastIndexOf(before))
                // Historical release IDs and fresh converter IDs differ. Match the entire original.
                val id = db.query(
                    """SELECT id FROM poems WHERE type='song_ci'
                       AND author_name=? AND title=? AND content=? LIMIT 2""",
                    arrayOf(fix.getString("author"), fix.getString("title"), original)
                ).use { if (it.count == 1 && it.moveToFirst()) it.getString(0) else null }
                if (id != null) {
                    db.execSQL("UPDATE poems SET content=? WHERE id=?",
                        arrayOf(original.replace(before, fix.getString("after")), id))
                } else {
                    Log.i("OfflineEdition", "Already revised or no unique match: ${fix.getString("baselineId")}")
                }
            }
            // Static, packaged SQL shared with the offline builder. Never read from a download.
            assets.open("gap-notes-v2.sql").bufferedReader().use { db.execSQL(it.readText()) }
            db.execSQL("INSERT OR IGNORE INTO offline_editions VALUES ($REVISION)")
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }
}
