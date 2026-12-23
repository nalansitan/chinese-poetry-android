"""Build the bundled OFL subset from the pinned Plangothic static fonts."""
import hashlib
from pathlib import Path
import sqlite3
import sys

from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

HASHES = [
    "550b5d0775b15405946b18f4843df439a51e69508d7e6778d94c1f7a53dc5ad6",
    "681933370adfe0fc7253f77735275a82fea09fe4f8adba907bdeb46c110daf8f",
]


def build(database, files, output):
    chars = set()
    with sqlite3.connect(database.resolve().as_uri() + "?mode=ro", uri=True) as db:
        for title, author, content in db.execute("SELECT title,author_name,content FROM poems"):
            chars.update(title + author + content)
        for name, in db.execute("SELECT name FROM authors"):
            chars.update(name)
    wanted = {ord(c) for c in chars if 0x3400 <= ord(c) <= 0x4DBF or 0x20000 <= ord(c) <= 0x323AF}
    Path("app/src/androidTest/assets/rare-han.txt").write_text(
        "".join(map(chr, sorted(wanted))), encoding="utf-8")
    glyphs = {".notdef": TTGlyphPen(None).glyph()}
    metrics = {".notdef": (1000, 0)}
    cmap = {}
    for path, digest in zip(files, HASHES):
        if hashlib.sha256(path.read_bytes()).hexdigest() != digest:
            raise ValueError(f"Unexpected source font: {path}")
        font = TTFont(path)
        source = font.getBestCmap()
        outlines = font.getGlyphSet()
        for cp in sorted(wanted.intersection(source).difference(cmap)):
            name = f"u{cp:05X}"
            pen = TTGlyphPen(None)
            glyph = font["glyf"][source[cp]]
            if glyph.isComposite():
                from fontTools.pens.recordingPen import DecomposingRecordingPen
                recording = DecomposingRecordingPen(outlines)
                outlines[source[cp]].draw(recording)
                recording.replay(pen)
            else:
                outlines[source[cp]].draw(pen)
            glyphs[name] = pen.glyph()
            metrics[name] = font["hmtx"][source[cp]]
            cmap[cp] = name
    print(f"Bundled {len(cmap)}/{len(wanted)}. Device fallback: {len(wanted)-len(cmap)}")
    if not set(map(ord, "𡌴𡏖")).issubset(cmap):
        raise ValueError("Missing 小蓬莱歌 glyphs")
    builder = FontBuilder(1000, isTTF=True)
    builder.setupGlyphOrder(list(glyphs))
    builder.setupCharacterMap(cmap)
    builder.setupGlyf(glyphs)
    builder.setupHorizontalMetrics(metrics)
    builder.setupHorizontalHeader(ascent=1160, descent=-288)
    builder.setupNameTable(dict(familyName="Poetry Rare Han", styleName="Regular",
        fullName="Poetry Rare Han Regular", psName="PoetryRareHan-Regular",
        copyright=font["name"].getDebugName(0), licenseDescription=font["name"].getDebugName(13),
        licenseInfoURL="https://openfontlicense.org/"))
    builder.setupOS2(sTypoAscender=880, sTypoDescender=-120, usWinAscent=1160, usWinDescent=288)
    builder.setupPost()
    builder.font["head"].created = builder.font["head"].modified = 3800000000
    builder.font.recalcTimestamp = False
    builder.save(output)


if __name__ == "__main__":
    db, p1, p2, target = map(Path, sys.argv[1:])
    build(db, [p1, p2], target)
