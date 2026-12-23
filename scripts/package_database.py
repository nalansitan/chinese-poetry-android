#!/usr/bin/env python3
"""Create a reproducible Release asset from a closed, checkpointed SQLite database."""
import argparse
import gzip
import hashlib
import json
import sqlite3
from pathlib import Path
from typing import Optional


def package_database(database: Path, output: Path, *, data_version: Optional[int] = None,
                     download_url: Optional[str] = None, schema_version: int = 1,
                     min_app_version_code: Optional[int] = None, release_notes: Optional[str] = None) -> dict:
    if release_notes is not None and (not data_version or not release_notes.strip() or len(release_notes.encode()) > 4096):
        raise ValueError("Expected signed release notes of 1 to 4096 UTF-8 bytes")
    if (data_version is None) != (download_url is None):
        raise ValueError("data_version and download_url must be provided together")
    if (data_version is None) != (min_app_version_code is None):
        raise ValueError("signed releases require --min-app-version-code")
    if data_version is not None:
        if not 10400 <= min_app_version_code <= 2100000000:
            raise ValueError("corpus releases require at least Android app v1.4 (10400)")
        if data_version <= 0 or schema_version != 1:
            raise ValueError("Expected a positive data version and supported schema version 1")
        prefix = "https://github.com/nalansitan/chinese-poetry-android/releases/download/corpus-"
        if not download_url.startswith(prefix) or any(c.isspace() for c in download_url):
            raise ValueError("Expected a public GitHub Release asset URL")
    with sqlite3.connect(f"{database.resolve().as_uri()}?mode=ro", uri=True) as conn:
        if conn.execute("PRAGMA quick_check").fetchone()[0] != "ok":
            raise ValueError("SQLite quick_check failed")
        tables = {row[0] for row in conn.execute("SELECT name FROM sqlite_master WHERE type='table'")}
        if not {"poems", "authors"}.issubset(tables):
            raise ValueError("Expected poetry tables: poems, authors")
    if Path(str(database) + "-wal").exists():
        raise ValueError("Checkpoint and close the database before packaging (WAL exists)")
    output.mkdir(parents=True, exist_ok=True)
    archive = output / "poetry.db.gz"
    digest = hashlib.sha256()
    with database.open("rb") as source, archive.open("wb") as target:
        with gzip.GzipFile(filename="", mode="wb", fileobj=target, mtime=0) as compressed:
            while chunk := source.read(1024 * 1024):
                digest.update(chunk)
                compressed.write(chunk)
    compressed_digest = hashlib.sha256()
    with archive.open("rb") as source:
        while chunk := source.read(1024 * 1024):
            compressed_digest.update(chunk)
    manifest = {
        "database_sha256": digest.hexdigest(),
        "database_size": database.stat().st_size,
        "archive_sha256": compressed_digest.hexdigest(),
        "archive_size": archive.stat().st_size,
    }
    if data_version is not None:
        manifest.update(data_version=data_version, min_app_version_code=min_app_version_code, schema_version=schema_version, download_url=download_url)
    if release_notes:
        manifest["release_notes"] = release_notes.strip()
    (output / "database-manifest.sig").unlink(missing_ok=True)
    (output / "database-manifest.json").write_text(json.dumps(manifest, indent=2, ensure_ascii=False) + "\n")
    (output / "SHA256SUMS").write_text(f"{manifest['archive_sha256']}  poetry.db.gz\n")
    return manifest


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("database", type=Path)
    parser.add_argument("output", type=Path)
    parser.add_argument("--data-version", type=int)
    parser.add_argument("--min-app-version-code", type=int)
    parser.add_argument("--release-notes")
    parser.add_argument("--download-url")
    parser.add_argument("--schema-version", type=int, default=1)
    args = parser.parse_args()
    print(json.dumps(package_database(args.database, args.output, data_version=args.data_version,
                                      download_url=args.download_url, schema_version=args.schema_version,
                                      min_app_version_code=args.min_app_version_code, release_notes=args.release_notes), indent=2))
