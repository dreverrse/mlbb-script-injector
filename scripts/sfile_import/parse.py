#!/usr/bin/env python3
"""Parse sfile.co titles into (hero, script name).

Titles are free-form uploader text in two shapes:
    "Granger Legend - Lightborn"          hero first
    "Valentine - Fix SFX Fanny Aot"       variant first
The hero is found by matching the known MLBB hero list; the rest of the title
(minus the hero token) becomes the script name.
"""
import json
import os
import re
import sys

HERE = os.path.dirname(os.path.abspath(__file__))
REPO = os.environ.get("SHURA_REPO", os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__)))))

EXTRA_HEROES = [
    "Obsidia", "Zetian", "Kalea", "Suyou", "Lukas", "Ixia", "Luo", "Yve",
    "Yi Sun Shin", "Chang e", "Popol Kupa", "Hanzo", "Jawhead", "Gatotkaca",
    "Kaja", "Karina", "Kimmy", "Lolita", "Lylia", "Mathilda", "Minsitthar",
    "Nana", "Natalia", "Rafaela", "Saber", "Selena", "Silvanna", "Sun",
    "Terizla", "Tigreal", "Uranus", "Vale", "Valentina", "Valir", "Vexana",
    "X.Borg", "Yin", "Yu Zhong", "Yss", "Zhuxin", "Zilong", "Zetian",
    "Cici", "Chip", "Khalid", "Khaleed", "Masha", "Badang", "Barats", "Baxia",
    "Belerick", "Benedetta", "Brody", "Carmilla", "Cecilion", "Chip", "Dyrroth",
    "Edith", "Esmeralda", "Eudora", "Fanny", "Faramos", "Floryn", "Fredrinn",
    "Freya", "Gloo", "Gord", "Granger", "Guinevere", "Gusion", "Hanabi",
    "Harith", "Harley", "Hayabusa", "Helcurt", "Hilda", "Irithel", "Ixia",
    "Jawhead", "Johnson", "Joy", "Julian", "Kadita", "Kagura", "Kaja", "Kalea",
    "Karrie", "Khufra", "Kimmy", "Lancelot", "Lapu Lapu", "Layla", "Leomord",
    "Lesley", "Ling", "Lolita", "Lunox", "Luo Yi", "Lylia", "Martis", "Mathilda",
    "Melissa", "Minotaur", "Minsitthar", "Miya", "Moskov", "Nana", "Natan",
    "Natalia", "Nolan", "Novaria", "Obsidia", "Odette", "Paquito", "Pharsa",
    "Popol Kupa", "Rafaela", "Roger", "Ruby", "Saber", "Selena", "Silvanna",
    "Sun", "Suyou", "Terizla", "Thamuz", "Tigreal", "Uranus", "Vale",
    "Valentina", "Valir", "Vexana", "Xavier", "Yi Sun Shin", "Yin", "Yu Zhong",
    "Yss", "Zetian", "Zhuxin", "Zilong", "Zhask", "Zhuxin", "Zetian",
]

# Multi-word heroes first so "Lapu Lapu" wins over "Lapu" and "Yu Zhong" over "Yu".
def hero_list() -> list[str]:
    names: set[str] = set(EXTRA_HEROES)
    for p in (
        os.path.join(REPO, "app/src/main/assets/library/index.json"),
    ):
        d = json.load(open(p))
        names |= {s["hero"] for s in d["scripts"]}
    hk = open(os.path.join(REPO, "app/src/main/java/com/dreverrse/shurascript/HeroSkinIndex.kt")).read()
    for m in re.finditer(r'"([a-z ]+)" to mapOf', hk):
        names.add(m.group(1).title())
    names = {n.strip() for n in names if n.strip()}
    # drop junk from the existing catalog
    names -= {"Hayabusha", "Minssithar", "Lapu", "Popol", "Yss"}
    names |= {"Lapu Lapu", "Popol Kupa", "Yss", "Yi Sun Shin", "Yu Zhong", "Luo Yi"}
    return sorted(names, key=lambda n: (-len(n), n))


HEROES = hero_list()


def find_hero(title: str) -> list[tuple[str, int, int]]:
    """All hero matches in the title, longest-name-first, non-overlapping."""
    hits: list[tuple[str, int, int]] = []
    low = title.lower()
    for h in HEROES:
        hl = h.lower()
        for m in re.finditer(r"(?<![a-z])" + re.escape(hl) + r"(?![a-z])", low):
            hits.append((h, m.start(), m.end()))
    hits.sort(key=lambda t: (t[1], -(t[2] - t[1])))
    keep: list[tuple[str, int, int]] = []
    for h, a, b in hits:
        if any(not (b <= ka or a >= kb) for _, ka, kb in keep):
            continue
        keep.append((h, a, b))
    return keep


def clean(s: str) -> str:
    s = re.sub(r"[\s\-–—_:]+$", "", s)
    s = re.sub(r"^[\s\-–—_:]+", "", s)
    s = re.sub(r"\s+", " ", s)
    return s.strip()


ALIASES = {"xaiver": "Xavier"}

# Hero names the bundled catalog already uses for the same hero. New entries reuse them so
# "Semua" and the UI Hero Wardrobe do not show two groups for one hero.
CANON = {"Lapu Lapu": "Lapu", "Popol Kupa": "Popol", "Yu Zhong": "Yuzhong"}


def parse(title: str) -> dict:
    for wrong, right in ALIASES.items():
        title = re.sub(r"(?i)\b" + wrong + r"\b", right, title)
    hits = find_hero(title)
    if not hits:
        return {"hero": None, "name": title, "candidates": []}
    hero, a, b = hits[0]
    hero = CANON.get(hero, hero)
    rest = clean(title[:a] + " " + title[b:])
    rest = re.sub(r"\s*-\s*$", "", rest)
    # collapse a leading dash left behind when the hero sat at the front
    rest = re.sub(r"^\s*-\s*", "", rest)
    rest = clean(rest)
    if not rest:
        rest = "Default"
    return {"hero": hero, "name": rest, "candidates": [h for h, _, _ in hits]}


if __name__ == "__main__":
    files = json.load(open(os.path.join(HERE, "files.json")))
    nope, multi = [], []
    for f in files:
        r = parse(f["title"])
        if not r["hero"]:
            nope.append(f["title"])
        elif len(r["candidates"]) > 1:
            multi.append((f["title"], r["candidates"], r["hero"], r["name"]))
    print("unmatched:", len(nope))
    for t in nope:
        print("  ", t)
    print("multi:", len(multi))
    for t in multi:
        print("  ", t)
    if len(sys.argv) > 1 and sys.argv[1] == "-a":
        for f in files:
            r = parse(f["title"])
            print(f"{r['hero'] or '??':<12} | {r['name']:<44} | {f['title']}")
