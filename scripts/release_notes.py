"""Render CHANGELOG.md or print a single GitHub release body from the offline history."""
import argparse
import json
from pathlib import Path

root = Path(__file__).resolve().parents[1]
parser = argparse.ArgumentParser(description=__doc__)
parser.add_argument("--version", help="Print only this version, e.g. 1.5")
parser.add_argument("--check", action="store_true")
args = parser.parse_args()
history = json.loads((root / "app/src/main/assets/releases.json").read_text(encoding="utf-8"))
sections = ["# 更新日志"]
for group, prefix in [("app", "v"), ("data", "数据版 ")]:
    seen = set()
    for entry in history[group]:
        version = entry["version"]
        if version in seen or not entry["body"].strip():
            parser.error(f"Invalid entry {version}")
        seen.add(version)
        section = f"## {prefix}{version} · {entry['title']}\n\n{entry['body']}"
        sections.append(section)
        if version == args.version:
            print(section)
            raise SystemExit()
if args.version:
    parser.error("Unknown version")
path = root / "CHANGELOG.md"
output = "\n\n".join(sections) + "\n"
if args.check:
    if output != path.read_text(encoding="utf-8"):
        parser.error("Regenerate CHANGELOG.md with scripts/release_notes.py")
else:
    path.write_text(output, encoding="utf-8")
