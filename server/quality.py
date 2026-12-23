"""Read-only quality audit and optional upgraded copy of a released database."""
import argparse
from collections import Counter, defaultdict
import hashlib
import json
from pathlib import Path
import re
import sqlite3

from edition import apply_edition

ISSUE_SHA = "04411ff5a0695fa3db7ec65338a4f64e04fea55b1dca416004d624d554b1a47d"
PRIVATE = re.compile("[\ue000-\uf8ff\U000f0000-\U000ffffd\U00100000-\U0010fffd]")
EXTENDED = re.compile("[\U00020000-\U000323af]")


def flags(text):
    result = {}
    if not text.strip():
        result["empty"] = True
    if "□" in text:
        result["squares"] = text.count("□")
        result["longest"] = max(map(len, re.findall("□+", text)))
        if not re.search(r"\w", text):
            result["only_gaps"] = True
    if "�" in text:
        result["replacement"] = text.count("�")
    if PRIVATE.search(text):
        result["private_use"] = True
    if EXTENDED.search(text):
        result["font_check"] = True
    return result


def audit(db, output):
    counts = Counter()
    query = "SELECT id,type,title,author_name,content FROM poems ORDER BY id"
    with output.open("w", encoding="utf-8") as report:
        for key, category, title, author, content in db.execute(query):
            counts["works"] += 1
            issues = {}
            for field, text in (("title", title), ("author", author), ("content", content)):
                found = flags(text)
                if found:
                    issues[field] = found
                    for flag in found:
                        counts[f"{field}.{flag}"] += 1
                    counts[f"{field}.square_chars"] += found.get("squares", 0)
            if issues:
                report.write(json.dumps(dict(id=key, type=category, title=title,
                                             author=author, issues=issues), ensure_ascii=False) + "\n")
    return counts


def compare_song(db, issue, output):
    body = json.loads(issue.read_text(encoding="utf-8"))["body"]
    if hashlib.sha256(body.encode()).hexdigest() != ISSUE_SHA:
        raise ValueError("Issue #261 已发生变化，需复核清单格式及版本")
    # Preserve duplicate clues and ambiguous matches. Never apply suggestions here.
    clues = []
    index = defaultdict(set)
    group = None
    for line in body.splitlines():
        if re.fullmatch(r"### ci\.song\.\d+\.json", line):
            group = line[4:]
        elif group and line.strip():
            phrase = line.strip()
            clues.append((group, phrase))
            index[phrase[:2]].add(phrase)
    if len(clues) != 4278:
        raise ValueError("勘误清单不全")
    matches = defaultdict(list)
    for key, text in db.execute("SELECT id,content FROM poems WHERE type='song_ci' ORDER BY id"):
        candidates = set()
        for i in range(len(text)):
            candidates.update(index.get(text[i:i+2], ()))
            candidates.update(index.get(text[i], ()))
        for phrase in candidates:
            if phrase in text:
                matches[phrase].append(key)
    counts = Counter()
    with output.open("w", encoding="utf-8") as report:
        for group, phrase in clues:
            ids = matches[phrase]
            status = "unmatched" if not ids else "unique" if len(ids) == 1 else "ambiguous"
            counts[status] += 1
            report.write(json.dumps(dict(source=group, phrase=phrase, status=status,
                                         ids=ids), ensure_ascii=False) + "\n")
    return counts


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("database", type=Path)
    parser.add_argument("output", type=Path, help="new directory")
    parser.add_argument("--issue", type=Path, help="GitHub issue 261 API JSON")
    parser.add_argument("--upgrade", action="store_true", help="create a separate upgraded copy")
    args = parser.parse_args()
    args.output.mkdir(parents=True, exist_ok=False)
    db = sqlite3.connect(args.database.resolve().as_uri() + "?mode=ro", uri=True)
    summary = {"baseline": audit(db, args.output / "quality.jsonl")}
    if args.issue:
        summary["song_ci"] = compare_song(db, args.issue, args.output / "song-ci.jsonl")
    if args.upgrade:
        copy = sqlite3.connect(args.output / "poetry.db")
        db.backup(copy)
        copy.execute("PRAGMA foreign_keys=ON")
        with copy:
            summary["corrected"] = apply_edition(copy)
            if copy.execute("PRAGMA foreign_key_check").fetchone():
                raise ValueError("存在孤立记录")
        summary["upgraded"] = audit(copy, args.output / "upgraded.jsonl")
        copy.close()
    db.close()
    result = json.dumps(summary, ensure_ascii=False, indent=2)
    (args.output / "summary.json").write_text(result + "\n", encoding="utf-8")
    print(result)


if __name__ == "__main__":
    main()
