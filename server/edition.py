"""Build and apply the offline edition shared with Android."""
import hashlib
import json
from pathlib import Path

from opencc import OpenCC

ASSETS = Path(__file__).with_name("editions")
SOURCE_SHA = "ba10ec02849d58bebcc8da575dda3da07a1123e2a31dab3f734acd95d48c5cac"


def build_guwen(source):
    raw = source.read_bytes()
    if hashlib.sha256(raw).hexdigest() != SOURCE_SHA:
        raise ValueError("古文观止底本变更，请核对卷次、篇序与永久 ID 后再更新")
    convert = OpenCC("t2s").convert
    works = []
    for volume, book in enumerate(json.loads(raw)["content"], 1):
        for number, work in enumerate(book["content"], 1):
            dynasty, author = convert(work["author"].strip()).split("：", 1)
            author = author.removesuffix(" 撰").removeprefix("西晋·")
            content = convert("\n".join(work["paragraphs"]).strip())
            # 《史记》卷一百二十六，详见 DATA_SOURCES.md。只校正此处私用字。
            if work["chapter"] == "滑稽列傳":
                content = content.replace("鞠\ue031，侍酒于前", "鞠跽，侍酒于前")
            works.append(dict(
                id=f"guwen_{volume:02}_{number:03}",
                title=convert(work["chapter"].strip()),
                author=author, dynasty=dynasty.removesuffix("代"),
                chapter=convert(book["title"]), section=convert(work["source"]),
                content=content,
            ))
    if len(works) != 222 or any(not row["content"] for row in works):
        raise ValueError("古文观止不完整")
    return works


def apply_edition(db):
    """Caller owns the transaction. Never delete/reinsert an existing work."""
    works = json.loads((ASSETS / "guwen-v1.json").read_text(encoding="utf-8"))
    for row in works:
        db.execute("""INSERT INTO poems
            (id, type, title, author_name, dynasty, chapter, section, content)
            SELECT :id,'guwen',:title,:author,:dynasty,:chapter,:section,:content
            WHERE NOT EXISTS (SELECT 1 FROM poems WHERE id=:id)""", row)
    applied = []
    for fix in json.loads((ASSETS / "song-ci-v1.json").read_text(encoding="utf-8")):
        if not fix["evidence"] or fix["original"].count(fix["before"]) != 1:
            raise ValueError(fix["baselineId"])
        ids = db.execute("""SELECT id FROM poems WHERE type='song_ci'
            AND author_name=:author AND title=:title AND content=:original""", fix).fetchall()
        if len(ids) == 1:
            revised = fix["original"].replace(fix["before"], fix["after"])
            db.execute("UPDATE poems SET content=? WHERE id=?", (revised, ids[0][0]))
            applied.append(ids[0][0])
    db.execute((ASSETS / "gap-notes-v2.sql").read_text(encoding="utf-8"))
    return applied


if __name__ == "__main__":
    import sys
    works = build_guwen(Path(sys.argv[1]))
    (ASSETS / "guwen-v1.json").write_text(
        json.dumps(works, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
