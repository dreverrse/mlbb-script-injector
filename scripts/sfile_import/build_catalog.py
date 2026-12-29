#!/usr/bin/env python3
"""Pack the downloaded sfile.co archives into new segments and extend the catalog.

Existing segments (seg_00..seg_NN) are never renumbered or rewritten: new archives
append into fresh segments starting at max+1, so old entries keep their ranges.

Input:  files.json, meta/*.json, zips/<short>.zip, repo index.json
Output: out/seg_NN, out/index.json, out/new_entries.json
"""
import hashlib
import json
import os
import re
import sys
import zipfile

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.environ.get("SHURA_REPO", os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))
INDEX = os.path.join(REPO, "app/src/main/assets/library/index.json")
SEG_MAX = 44 * 1024 * 1024
# A handful of archives are 60-88 MB (Obsidia/Kagura/Freya Prime sets). They cannot be split
# across segments — the catalog addresses one archive as one byte range — so each such archive
# gets a segment of its own, capped only by what a single release asset can carry.
SEG_HARD_MAX = 96 * 1024 * 1024

# Extensions a skin script may carry. Anything else makes the archive suspect and it is
# dropped from the catalog instead of shipped.
ALLOWED = {
    ".unity3d", ".bnk", ".png", ".ogg", ".jpg", ".jpeg", ".webp", ".md", ".txt",
    ".wem", ".bank", ".ttf", ".json", ".particle", ".mat", ".anim", ".bytes",
}
FORBIDDEN = {".exe", ".apk", ".dex", ".so", ".js", ".ts", ".lua", ".sh", ".bat", ".cmd", ".jar", ".py"}

sys.path.insert(0, HERE)
from parse import parse as parse_title  # noqa: E402


def slugify(s: str) -> str:
    s = s.lower()
    s = re.sub(r"[^a-z0-9]+", "-", s)
    return re.sub(r"-{2,}", "-", s).strip("-")


def classify(name: str, entries: list[str]) -> str:
    """Mirror scripts/build_segments.py:classify_type in the repo."""
    text = name.lower()
    paths = " ".join(entries).lower()
    if any(k in text for k in ("button", "hud")):
        return "button"
    if any(k in text for k in ("walk", "animasi", "animation")):
        return "walkanim"
    if any(k in text for k in ("effect", "efek")):
        return "effect"
    if "emote" in text:
        return "emote"
    if "map" in text or "scene" in text:
        return "map"
    if "ui/android" in paths and "art/android" not in paths:
        return "button"
    return "skin"


def inspect_zip(path: str) -> tuple[list[str], str | None, list[str]]:
    """Entry names + rejection reason + odd-extension notes.

    Only executables/code and traversal paths reject an archive. Uploader junk
    (desktop.ini, macOS `._*` forks, a renamed `.unity3d1`) is reported but kept:
    ScriptSafety gates installs at deploy time, and dropping the whole skin over a
    stray desktop.ini would lose real content.
    """
    try:
        with zipfile.ZipFile(path) as z:
            infos = [i for i in z.infolist() if not i.is_dir()]
            if not infos:
                return [], "empty archive", []
            names = [i.filename for i in infos]
            notes = []
            for i in infos:
                n = i.filename

                if n.startswith("/") or ".." in n.replace("\\", "/").split("/"):
                    return [], f"path traversal: {n[:60]}", []
                ext = os.path.splitext(n)[1].lower()

                if ext in FORBIDDEN:
                    return [], f"forbidden file: {n[:60]}", []
                if ext and ext not in ALLOWED:
                    notes.append(ext)
            return names, None, notes
    except zipfile.BadZipFile:
        return [], "bad zip", []


def main() -> int:
    apply = "--apply" in sys.argv
    files = json.load(open(os.path.join(HERE, "files.json")))
    index = json.load(open(INDEX))
    have_ids = {s["id"] for s in index["scripts"]}
    have_sha = {s["sha256"]: s["id"] for s in index["scripts"]}
    segs = list(index["segments"])
    next_seg = max(int(s["name"].split("_")[1]) for s in segs) + 1

    cands, rejected, dupes, junk = [], [], [], __import__("collections").Counter()
    seen_sha = dict(have_sha)
    for f in files:
        short = f["short"]
        mp = os.path.join(HERE, "meta", short + ".json")
        zp = os.path.join(HERE, "zips", short + ".zip")
        if not (os.path.exists(mp) and os.path.exists(zp)):
            rejected.append((f["title"], "not downloaded"))
            continue
        meta = json.load(open(mp))
        if meta["sha256"] in seen_sha:
            dupes.append((f["title"], seen_sha[meta["sha256"]]))
            continue
        names, why, notes = inspect_zip(zp)
        if why:
            rejected.append((f["title"], why))
            continue
        junk.update(notes)
        p = parse_title(f["title"])
        if not p["hero"]:
            rejected.append((f["title"], "no hero"))
            continue
        base = "script-skin-" + slugify(f["title"])
        sid, n = base, 1
        while sid in have_ids:  # two uploads share a title slug (Claude Prime - M6)
            n += 1
            sid = f"{base}-{n}"
        have_ids.add(sid)
        seen_sha[meta["sha256"]] = sid
        cands.append(
            dict(
                id=sid,
                name=p["name"],
                hero=p["hero"],
                files=len(names),
                size=os.path.getsize(zp),
                sha256=meta["sha256"],
                replaces="basic",
                type=classify(f["title"], names),
                short=short,
                title=f["title"],
                zip=zp,
            )
        )

    cands.sort(key=lambda c: (c["hero"].lower(), c["name"].lower(), c["id"]))
    print(f"new={len(cands)} rejected={len(rejected)} dupes={len(dupes)} odd_ext={dict(junk)}")
    for t, why in rejected[:30]:
        print("  reject:", why, "|", t)
    for t, other in dupes[:30]:
        print("  dupe:", t, "==", other)

    out = os.path.join(HERE, "out")
    os.makedirs(out, exist_ok=True)
    for stale in os.listdir(out):
        if stale.startswith("seg_"):
            os.remove(os.path.join(out, stale))

    entries, seg_files = [], []
    seg_name, offset, cur = None, 0, None
    size = 0

    def open_seg(i: int):
        n = f"seg_{i:02d}"
        return n, open(os.path.join(out, n), "wb"), 0

    si = next_seg
    for c in cands:
        if c["size"] > SEG_HARD_MAX:
            raise SystemExit(f"archive larger than a single release asset: {c['id']} {c['size']}")
        alone = c["size"] > SEG_MAX
        if cur is None or alone or (size + c["size"] > SEG_MAX):
            if cur is not None:
                cur.close()
                segs.append(dict(name=seg_name, size=size))
                seg_files.append(seg_name)
            seg_name, cur, size = open_seg(si)
            si += 1
            offset = 0
        data = open(c["zip"], "rb").read()
        if len(data) != c["size"] or hashlib.sha256(data).hexdigest() != c["sha256"]:
            raise SystemExit(f"archive changed on disk: {c['id']}")
        cur.write(data)
        entries.append(
            dict(
                id=c["id"], name=c["name"], hero=c["hero"], files=c["files"], size=c["size"],
                segment=seg_name, offset=offset, length=len(data), sha256=c["sha256"],
                replaces="basic", type=c["type"],
            )
        )
        offset += len(data)
        size += len(data)
        if alone:
            cur.close()
            segs.append(dict(name=seg_name, size=size))
            seg_files.append(seg_name)
            cur, seg_name, size, offset = None, None, 0, 0
    if cur is not None:
        cur.close()
        segs.append(dict(name=seg_name, size=size))
        seg_files.append(seg_name)

    all_scripts = index["scripts"] + entries
    all_scripts.sort(key=lambda e: (e["hero"].lower(), e["name"].lower()))
    new_index = dict(
        version=int(index.get("version", 4)) + 1,
        source="sfile.co/7939701774762375 (Whale) + droids.id",
        segments=segs,
        scripts=all_scripts,
    )
    ip = os.path.join(out, "index.json")
    json.dump(new_index, open(ip, "w"), indent=1)
    json.dump(entries, open(os.path.join(out, "new_entries.json"), "w"), indent=1)
    total = sum(e["size"] for e in all_scripts)
    print(
        f"segments {next_seg}..{si - 1} ({len(seg_files)} new), "
        f"entries {len(all_scripts)} ({len(entries)} new), "
        f"library {total / 1048576:.0f} MB, index {os.path.getsize(ip)} bytes"
    )
    if apply:
        json.dump(new_index, open(INDEX, "w"), indent=1)
        print("wrote", INDEX)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
