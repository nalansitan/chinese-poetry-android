package com.nalansitan.chinesepoetry.data.local.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.json.JSONArray
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineEditionTest {
    @Test
    fun replayDoesNotDeleteHistoryOrResetFavorites() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val room = Room.inMemoryDatabaseBuilder(context, PoetryDatabase::class.java).build()
        try {
            val db = room.openHelper.writableDatabase
            val fix = context.assets.open("song-ci-v1.json").bufferedReader().use {
                JSONArray(it.readText()).getJSONObject(0)
            }
            db.execSQL(
                """INSERT INTO poems (id,type,title,author_name,dynasty,content,is_favorite,created_at)
                   VALUES ('old','song_ci',?,?,'宋',?,1,123)""",
                arrayOf(fix.getString("title"), fix.getString("author"), fix.getString("original"))
            )
            db.execSQL("INSERT INTO user_activities VALUES ('a','old','history',456)")
            db.execSQL("INSERT INTO user_activities VALUES ('b','old','favorite',457)")
            db.execSQL("""INSERT INTO poems (id,type,title,author_name,dynasty,content,notes)
                VALUES ('gap','song_shi','小蓬莱歌','王𡌴','宋','僊之山兮□□，僊之水兮委陀。','旧注')""")
            repeat(2) { OfflineEdition.apply(db, context.assets) }
            // Simulate a subsequent content update that supplied the old wording again.
            db.execSQL("UPDATE poems SET content=? WHERE id='old'", arrayOf(fix.getString("original")))
            OfflineEdition.apply(db, context.assets, refresh = true)
            db.query("SELECT notes FROM poems WHERE id='gap'").use {
                check(it.moveToFirst())
                val notes = it.getString(0)
                check(notes.startsWith("旧注\n\n【缺文说明】") && notes.contains("处州府志"))
                assertEquals(notes.indexOf("【缺文说明】"), notes.lastIndexOf("【缺文说明】"))
            }
            fun count(sql: String) = db.query(sql).use { it.moveToFirst(); it.getInt(0) }
            assertEquals(222, count("SELECT count(*) FROM poems WHERE type='guwen'"))
            assertEquals(2, count("SELECT count(*) FROM user_activities WHERE poem_id='old'"))
            db.query("SELECT content,is_favorite,created_at FROM poems WHERE id='old'").use {
                check(it.moveToFirst())
                assertEquals(fix.getString("original").replace(fix.getString("before"), fix.getString("after")), it.getString(0))
                assertEquals(1, it.getInt(1))
                assertEquals(123, it.getInt(2))
            }
        } finally {
            room.close()
        }
    }
}
