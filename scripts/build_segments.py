#!/usr/bin/env python3
"""Builds the Shura Script catalog + library segments.

Input:  --crawl  directory with cat2.json (catalog rows), dl3.json (slug -> mediafire url)
                 and zips/<mediafire-id>.zip (one archive per script)
Output: --out    index.json  catalog (ships inside the APK, ~45 KB)
                 seg_NN      numbered segment files (whole archives back to back, <= SEG_MAX)

Every script becomes one byte range inside one segment, so the app can fetch just that
script with an HTTP Range request instead of bundling 2 GB of archives in the APK.
"""
import argparse
import hashlib
import json
import os
import re
import zipfile

SEG_MAX = 44 * 1024 * 1024
DROP = {'terbaru', 'update', 'no', 'password', 'full', 'efek', 'new', 'fix', 'bug',
        'kumpulan', 'for', 'and'}


def prettify(slug):
    return ' '.join(w.capitalize() for w in slug.split('-') if w not in DROP)


def zip_file_count(path):
    """Number of real entries; also proves the archive is readable end to end."""
    try:
        with zipfile.ZipFile(path) as z:
            names = [n for n in z.infolist() if not n.is_dir()]
            if not names:
                return None
            z.read(max(names, key=lambda x: x.file_size))
            return len(names)
    except Exception:
        return None


def zip_names(path):
    """Archive entry names, for type classification. Empty list on any read error."""
    try:
        with zipfile.ZipFile(path) as z:
            return [n for n in z.namelist() if not n.endswith('/')]
    except Exception:
        return []


def hero_and_name(slug):
    m = re.match(r'(?:kumpulan-)?script-skin-(.+)$', slug)
    rest = m.group(1) if m else slug
    if slug == 'kumpulan-script-skin-mobile-legends':
        return 'all', 'Paket semua hero'
    if slug.startswith('kumpulan-'):
        return rest.split('-')[0], 'Kumpulan script'
    parts = rest.split('-')
    return parts[0], prettify('-'.join(parts[1:])) or 'Default'


def classify_type(slug, name, zip_paths):
    """Script category from the slug/name and the archive's asset layout.

    skin     - hero model + skill assets (the default for a skin script)
    button   - custom HUD / skill-button assets
    walkanim - walking / idle / cityaction animation replacements
    effect   - battle / recall / spawn / elimination effects
    emote    - emote animations
    map      - map / scene replacements
    """
    text = f'{slug} {name}'.lower()
    paths = ' '.join(zip_paths).lower()
    if any(k in text for k in ('button', 'hud')):
        return 'button'
    if any(k in text for k in ('walk', 'animasi', 'animation')):
        return 'walkanim'
    if any(k in text for k in ('effect', 'efek')):
        return 'effect'
    if 'emote' in text:
        return 'emote'
    if 'map' in text or 'scene' in text:
        return 'map'
    # Content fallback: a script dominated by UI/button assets is a button script, etc.
    if 'ui/android' in paths and 'art/android' not in paths:
        return 'button'
    return 'skin'


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument('--crawl', default=os.path.expanduser('~/.hermes/cache/scratch/crawl'))
    ap.add_argument('--out', default='build-lib')
    args = ap.parse_args()

    rows = json.load(open(os.path.join(args.crawl, 'cat2.json')))
    dl = json.load(open(os.path.join(args.crawl, 'dl3.json')))
    by_url = {s: m.group(1) for s, u in dl.items() for m in [re.search(r'/file/([^/]+)/', u)] if m}
    zdir = os.path.join(args.crawl, 'zips')

    cands = []
    for r in rows:
        slug = r['slug']
        qkey = by_url.get(slug)
        if not qkey:
            continue
        path = os.path.join(zdir, qkey + '.zip')
        if not os.path.exists(path):
            continue
        files = zip_file_count(path)
        if not files:
            continue
        hero, name = hero_and_name(slug)
        pw = (r.get('pass') or '').strip()
        if pw.lower() in ('no', 'no password', '-', '–'):
            pw = ''
        cands.append(dict(slug=slug, path=path, size=os.path.getsize(path),
                          files=files, hero=hero, name=name, password=pw))

    cands.sort(key=lambda c: (c['hero'], c['name']))
    os.makedirs(args.out, exist_ok=True)
    for stale in os.listdir(args.out):
        if stale.startswith('seg_'):
            os.remove(os.path.join(args.out, stale))

    segs, cur, cur_len = [], [], 0
    for c in cands:
        if c['size'] > SEG_MAX:
            raise SystemExit(f"archive larger than the segment cap: {c['slug']} {c['size']}")
        if cur and cur_len + c['size'] > SEG_MAX:
            segs.append(cur)
            cur, cur_len = [], 0
        cur.append(c)
        cur_len += c['size']
    if cur:
        segs.append(cur)

    entries = []
    for si, seg in enumerate(segs):
        name = f'seg_{si:02d}'
        offset = 0
        with open(os.path.join(args.out, name), 'wb') as out:
            for c in seg:
                data = open(c['path'], 'rb').read()
                out.write(data)
                entry = dict(
                    id=c['slug'], name=c['name'], hero=c['hero'].capitalize(),
                    files=c['files'], size=c['size'], segment=name,
                    offset=offset, length=len(data),
                    sha256=hashlib.sha256(data).hexdigest(),
                    # Every archive in this library writes the hero's base asset paths.
                    replaces='basic',
                    type=classify_type(c['slug'], c['name'], zip_names(c['path'])),
                )
                if c['password']:
                    entry['password'] = c['password']
                entries.append(entry)
                offset += len(data)
        print(f'{name}: {len(seg)} scripts, {offset / 1048576:.1f} MB')

    entries.sort(key=lambda e: (e['hero'].lower(), e['name'].lower()))
    index = dict(
        version=3,
        source='droids.id',
        segments=[dict(name=f'seg_{i:02d}',
                       size=os.path.getsize(os.path.join(args.out, f'seg_{i:02d}')))
                  for i in range(len(segs))],
        scripts=entries,
    )
    ipath = os.path.join(args.out, 'index.json')
    json.dump(index, open(ipath, 'w'), indent=1)
    total = sum(e['size'] for e in entries)
    print(f"{len(entries)} scripts, {len({e['hero'] for e in entries})} heroes, "
          f"{total / 1048576:.1f} MB across {len(segs)} segments "
          f"(index {os.path.getsize(ipath)} bytes)")


if __name__ == '__main__':
    main()
