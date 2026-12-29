#!/usr/bin/env python3
"""Repack the 7z archives uploaded to sfile.co into zip.

The app extracts with java.util.zip, so a 7z payload is unusable as-is. Four of the 653
uploads are 7z (Lylia Neobeast x3, Argus Star Wars Elite); this unpacks each, rewrites it as a
zip with the same internal paths, and records the original archive hash in meta for provenance.

Run with the interpreter that has py7zr (termux python): it is not in the Hermes venv.
"""
import hashlib
import json
import os
import shutil
import sys
import tempfile
import zipfile

import py7zr

HERE = os.path.dirname(os.path.abspath(__file__))
ZIPS = os.path.join(HERE, "zips")
META = os.path.join(HERE, "meta")


def repack(short: str) -> None:
    src = os.path.join(ZIPS, short + ".zip")  # downloaded as .zip, really a 7z
    orig = hashlib.sha256(open(src, "rb").read()).hexdigest()
    tmp = tempfile.mkdtemp(prefix="repack-")
    try:
        with py7zr.SevenZipFile(src) as a:
            a.extractall(path=tmp)
            names = a.getnames()
        files = []
        with zipfile.ZipFile(src + ".new", "w", zipfile.ZIP_DEFLATED, compresslevel=6) as z:
            for root, _, fs in os.walk(tmp):
                for f in sorted(fs):
                    full = os.path.join(root, f)
                    rel = os.path.relpath(full, tmp).replace("\\", "/")
                    if rel in names or any(n.endswith("/" + f) or n == rel for n in names):
                        z.write(full, rel)
                        files.append(rel)
        if not files:
            raise SystemExit(f"{short}: nothing zipped")
        os.replace(src + ".new", src)
        meta = {
            "short": short,
            "sha256": hashlib.sha256(open(src, "rb").read()).hexdigest(),
            "size": os.path.getsize(src),
            "entries": len(files),
            "sample": files[:400],
            "repacked_from_7z_sha256": orig,
        }
        json.dump(meta, open(os.path.join(META, short + ".json"), "w"))
        print(f"{short}: {len(files)} files -> {meta['size']} bytes sha {meta['sha256'][:12]}")
    finally:
        shutil.rmtree(tmp, ignore_errors=True)


if __name__ == "__main__":
    for s in sys.argv[1:]:
        repack(s)
