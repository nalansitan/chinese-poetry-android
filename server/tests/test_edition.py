import json
import sqlite3
import unittest

import data_converter
from edition import ASSETS, apply_edition
from quality import flags


class EditionTests(unittest.TestCase):
    def setUp(self):
        self.db = sqlite3.connect(":memory:")
        self.addCleanup(self.db.close)
        self.db.execute("PRAGMA foreign_keys=ON")
        data_converter.create_tables(self.db)
        self.fixes = json.loads((ASSETS / "song-ci-v1.json").read_text(encoding="utf-8"))
        for fix in self.fixes:
            self.db.execute("""INSERT INTO poems
                (id,type,title,author_name,dynasty,content,is_favorite,created_at)
                VALUES (:baselineId,'song_ci',:title,:author,'宋',:original,1,123)""", fix)
            for kind in ("favorite", "history"):
                self.db.execute("INSERT INTO user_activities VALUES (?,?,?,?)",
                                (kind + fix["baselineId"], fix["baselineId"], kind, 456))
        self.db.commit()

    def test_replay_keeps_favorites_and_history(self):
        activities = "SELECT * FROM user_activities ORDER BY id"
        before = self.db.execute(activities).fetchall()
        with self.db:
            self.assertEqual(apply_edition(self.db), [x["baselineId"] for x in self.fixes])
            self.assertEqual(apply_edition(self.db), [])
        for fix in self.fixes:
            actual = self.db.execute(
                "SELECT content,is_favorite,created_at FROM poems WHERE id=:baselineId", fix
            ).fetchone()
            self.assertEqual(actual, (fix["original"].replace(fix["before"], fix["after"]), 1, 123))
        self.assertEqual(before, self.db.execute(activities).fetchall())
        self.assertEqual([], self.db.execute("PRAGMA foreign_key_check").fetchall())
        books = self.db.execute(
            "SELECT id,chapter,content FROM poems WHERE type='guwen' ORDER BY id"
        ).fetchall()
        self.assertEqual(222, len(books))
        self.assertEqual(12, len({book[1] for book in books}))
        self.assertEqual("guwen_01_001", books[0][0])
        for _, _, content in books:
            self.assertFalse(set(flags(content)) - {"font_check"})
        self.assertEqual((ASSETS / "NOTICE").read_bytes(),
                         (ASSETS.parents[1] / "NOTICE").read_bytes())

    def test_changed_and_ambiguous_rows_are_untouched(self):
        self.db.execute("UPDATE poems SET content=content||'异文' WHERE id=:baselineId", self.fixes[0])
        self.db.execute("""INSERT INTO poems (id,type,title,author_name,dynasty,content)
            VALUES ('other','song_ci',:title,:author,'宋',:original)""", self.fixes[1])
        self.assertEqual(apply_edition(self.db), [self.fixes[2]["baselineId"]])

    def test_gap_notes_append_once_and_match_the_correct_version(self):
        self.db.executemany("""INSERT INTO poems
            (id,type,title,author_name,dynasty,content,notes) VALUES (?,?,?,?,?,?,?)""", [
            ("a", "song_shi", "小蓬莱歌", "王𡌴", "宋", "僊之山兮□□，僊之水兮委陀。", "已有注释"),
            ("b", "song_shi", "残篇", "佚名", "宋", "□□，□□。", None),
            ("c", "tang_shi", "金谷怀古", "杜牧", "唐", "完整文本", None),
            ("d", "song_ci", "词", "佚名", "宋", "甲□。", "旧注"),
        ])
        apply_edition(self.db)
        apply_edition(self.db)
        notes = dict(self.db.execute("SELECT id,notes FROM poems"))
        self.assertTrue(notes["a"].startswith("已有注释\n\n【缺文说明】"))
        self.assertIn("处州府志", notes["a"])
        self.assertIn("暂无可读正文", notes["b"])
        self.assertIsNone(notes["c"])
        self.assertEqual(1, notes["d"].count("【缺文说明】"))
        self.assertIn("原因待核", notes["d"])

    def test_quality_categories(self):
        self.assertTrue(flags("□□，□□。")["only_gaps"])
        self.assertEqual(5, flags("诗□□□□□。")["longest"])
        self.assertEqual({"font_check": True}, flags("王𡌴"))
        self.assertEqual({"private_use": True, "replacement": 1}, flags("\ue031�"))
