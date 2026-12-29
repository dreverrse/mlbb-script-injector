#!/usr/bin/env python3
"""Scrape an sfile.co user's public file list.

The listing HTML carries one block per file:
    <a href="https://sfile.co/<short>"> TITLE </a>
    <p ...> SIZE </p>
Paginate with ?page=N until the page yields no new entries.
"""
import html
import json
import re
import sys
import urllib.request

UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 Chrome/139.0 Safari/537.36"

ENTRY = re.compile(
    r'<a href="https://sfile\.co/([A-Za-z0-9]{9,14})"[^>]*class="block truncate[^"]*">\s*(.*?)\s*</a>\s*<p[^>]*>\s*(.*?)\s*</p>',
    re.S,
)
TOTAL = re.compile(r"Total:\s*([\d]+)\s*files")


def fetch(url: str) -> str:
    req = urllib.request.Request(url, headers={"User-Agent": UA})
    with urllib.request.urlopen(req, timeout=60) as r:
        return r.read().decode("utf-8", "replace")


def scrape(user: str) -> list[dict]:
    files: list[dict] = []
    seen: set[str] = set()
    total = None
    page = 1
    while page <= 200:
        url = f"https://sfile.co/user/{user}/files" + (f"?page={page}" if page > 1 else "")
        body = fetch(url)
        if total is None:
            m = TOTAL.search(body)
            total = int(m.group(1)) if m else None
        rows = ENTRY.findall(body)
        if not rows:
            break
        new = 0
        for short, title, size in rows:
            if short in seen:
                continue
            seen.add(short)
            new += 1
            files.append(
                {
                    "short": short,
                    "title": html.unescape(re.sub(r"\s+", " ", title)).strip(),
                    "size": html.unescape(re.sub(r"\s+", " ", size)).strip(),
                    "url": f"https://sfile.co/{short}",
                }
            )
        print(f"page {page}: +{new} (total {len(files)}/{total})", file=sys.stderr)
        if new == 0:
            break
        if total is not None and len(files) >= total:
            break
        page += 1
    return files


def main() -> int:
    if len(sys.argv) < 3:
        print("usage: cands.py USER_ID OUT.json", file=sys.stderr)
        return 2
    files = scrape(sys.argv[1])
    with open(sys.argv[2], "w") as f:
        json.dump(files, f, indent=1)
    print(f"wrote {len(files)} entries -> {sys.argv[2]}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
