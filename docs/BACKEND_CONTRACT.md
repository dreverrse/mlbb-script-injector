# Shura Script — backend contract (for the UI)

This repository is the **backend only**. Everything that talks to Shizuku, the network and the
disk lives here; the screens are meant to be built by agy. The reference Compose UI in
`MainActivity.kt` is a thin demo client and may be deleted the moment agy's activity takes over.

## What the backend guarantees

| Concern | Owner | Where |
|---|---|---|
| Catalog of every skin script (843 scripts, 107 heroes, ~17 GB) | backend | `assets/library/index.json`, `ScriptStore` |
| Fetching a script archive on demand (HTTP range over segments, SHA-256 verified) | backend | `OtaLibrary` |
| Importing a ZIP or folder the user picked | backend | `ScriptStore.importZip/importFolder` |
| Backup + deploy into MLBB via Shizuku | backend | `Installer` |
| Restore / reset the game's assets | backend | `Installer.restore/resetGame` |
| Picking the one "best" script per hero | backend | `HeroPriority` |
| Rendering | **agy** | not here |

The APK deliberately carries **no skin archives**: the index is ~300 KB and each script is a byte
range inside one of 483 segment files published as release assets. The APK must stay under 50 MB
and CI fails the build if it does not.

## Entry point

```kotlin
val api = Shura.get(context)     // singleton, safe from any Activity
```

`ShuraApi` is the whole surface. Screens should not touch `ScriptStore`, `Installer`,
`OtaLibrary` or `ShizukuBridge` directly — those classes can change.

#### Safety & ban-protection layer (`ScriptSafety`)

Every script Shura Script deploys passes through `ScriptSafety` before anything is written to the
game. It is honest about what it can and cannot guarantee:

- **Virus/malware gate** — archives are scanned for executable/code files (`.exe`, `.apk`, `.dex`,
  `.so`, `.js`, …). A script carrying any of those is **refused** (`Risk.HIGH`) and never installed.
- **Ban-risk scoring** — `ScriptSafety.banRisk(report)` returns LOW / MEDIUM / HIGH. Cosmetic-only
  asset replacement with automatic backups stays LOW. No script can be *guaranteed* ban-free (Moonton's
  terms prohibit unauthorised modification), so the guard instead keeps every change cosmetic,
  reversible, and free of the patterns that most often trip anti-cheat.
- **Reversibility** — originals are backed up before being overwritten, so any install can be undone
  with `restore` / `restoreHero` / `resetAll`.

```kotlin
// Dispatchers.IO
val report = api.safetyReport(script)      // virus gate + ban-risk score
ScriptSafety.advice(report)                // one-line, UI-ready guidance
```

### Script types

Catalog entries carry a `type` field so the UI can group scripts by purpose:

| type | meaning |
|---|---|
| `skin` | hero model + skill assets (the default) |
| `button` | custom HUD / skill-button assets |
| `walkanim` | walking / idle / cityaction animation replacements |
| `effect` | battle / recall / spawn / elimination effects |
| `emote` | emote animations |
| `map` | map / scene replacements |

`SkinScript.scriptType` exposes it to the UI; `scripts/build_segments.py` classifies new archives by
slug/name and asset layout when the catalog is rebuilt.

## Reading state

```kotlin
api.shelf()            // List<SkinScript> — one best pick per hero (default screen)
api.catalog(query, hero) // List<SkinScript> — the full library, filtered
api.heroes()           // List<Pair<String, Int>> — (hero, script count) in pick-rate order
api.installedIds()     // Set<String>
api.summary()          // "843 script · 107 hero · 17038 MB di server" — subtitle under the title
api.storageUsed()      // bytes cached/extracted on the device
api.apkSize()          // bytes — for a storage card
api.shizuku           // ShizukuBridge.State (available/granted/bound/service)
```

`SkinScript` (the row model for the UI):

| field | meaning |
|---|---|
| `id` | stable id, use it as the list key and for every action |
| `name` | skin name, e.g. `"Collector"`, `"Soul Vessel"` |
| `hero` | hero name, Title Case, e.g. `"Aamon"` |
| `fileCount` | number of files the script deploys |
| `sizeBytes` | archive size (what the download costs) |
| `installed` | currently deployed into the game |
| `ready` | content already extracted on disk (otherwise Install will download first) |
| `builtin` | comes from the catalog (vs. a user import) |
| `password` | non-blank when the archive is password-protected — show it, the ZIP needs it |
| `defaultSourceSlot` | slot this archive replaces by default, `"basic"` for the whole library |
| `supportedSourceSlots` | slots the backend can deploy it onto — all of `basic/elite/special/starlight` |

### Actions (all blocking — call them from a background dispatcher)

```kotlin
api.install(script) { line -> /* progress/toast line */ }   // -> Boolean
api.restore(script) { line -> }                              // -> Boolean
api.resetAll { line -> }                                     // restores every installed script
api.delete(id)                                               // drops content + backups
api.importZip(uri, displayName)                              // -> Result<SkinScript>
api.importFolder(treeUri)                                    // -> Result<SkinScript>
api.clearCache()                                             // frees downloaded segments
api.requestShizuku(); api.refreshShizuku(); api.openShizukuManager()
```

`install` already handles the whole chain: download segment range → verify SHA-256 → unpack →
find the archive root → back up the game's originals → write through Shizuku. The `onLog`
callback fires on the calling thread; hop to main before touching UI state.

### Replace slots (contract from `docs/FRONTEND_TO_BACKEND.md`)

The Genshin wardrobe UI asks for per-slot replacement (*Chou Basic → Chou Kof*). The backend
implements that contract, and it is honest about what it can do:

| call | behaviour |
|---|---|
| `api.replaceSlots(hero)` | `List<HeroReplaceSlot>` — every known slot (`basic`, `elite`, `special`, `starlight`); `supported` is true only when the hero has that tier |
| `api.replace(slotId, target) { log }` | restores anything else deployed on that hero, then deploys `target` onto `slotId`; returns `false` for an unknown slot or a tier the hero does not own |
| `api.restoreHero(hero) { log }` | restores every active script of that hero back to the game's assets |
| `api.activeReplacements()` | `Map<heroLowercase, Pair<slotId, scriptId>>` — what is deployed right now |

**Archives ship the default-look names, slots remap onto MLBB's skin ordinal.** MLBB addresses a
hero's skins by number: the default look is `hero_<code>_skin`, the N-th skin in the hero's
release-ordered list is `hero_<code>_skinNN_*` (Novaria: Default `hero_jufa_skin`, Starlight
`hero_jufa_skin02_*`, Special `hero_jufa_skin04_*`). `ScriptLayout.remapForSlot(paths, slot, hero)`
uses the ordinal table in `HeroSkinIndex` (generated by `scripts/gen_skin_index.py` from Mobaskin's
hero list) to rename model bundles and skill/effect bundles onto that skin; audio/UI are untouched.
`HeroReplaceSlot.skinCode` carries the tag (`skin02`) or `""` for the default look. A hero without
the tier gets `supported = false` and the call is refused before any restore runs. Each catalog row
still carries `"replaces": "basic"` (the archive's own target); `supportedSlots` defaults to all
four slots.

The slot a script was deployed onto is persisted next to its manifest
(`filesDir/installs/<id>.slot`); `activeReplacements()` reads it back, and restore/reset delete it.

```kotlin
// Dispatchers.IO
val slots = api.replaceSlots("Chou")                  // basic -> supported
val target = api.catalog(hero = "Chou").first { it.name == "Kof" }
if (api.replace(slots.first { it.supported }.id, target, ::pushLog)) { /* refresh rows */ }
api.restoreHero("Chou", ::pushLog)
```

### Shizuku gate

Show the Shizuku card while `!api.shizuku.bound`:

- `available == false` → Shizuku isn't running → button opens the Shizuku app (`openShizukuManager`).
- `available && !granted` → button calls `requestShizuku()`; the result lands in the flow.
- `granted && !bound` → transient; the backend rebinds on its own.
- `bound` → Install is live.

## Compose state flow (suggested)

```kotlin
val api = remember { Shura.get(context) }
val shizuku by ShizukuBridge.state.collectAsState()
var rows by remember { mutableStateOf(emptyList<SkinScript>()) }
LaunchedEffect(Unit) { rows = withContext(Dispatchers.IO) { api.shelf() } }
```

Refresh `rows` after every successful action (install flips `installed`/`ready`).

## Design tokens the demo uses (free to replace)

Dark shell `#0B0D12`, card `#141922`, accent `#7C5CFF`, success `#3DDC97`, warning `#FFC857`,
danger `#E5544B`, muted text `#9AA4B2`. Two tabs: **Pilihan** (shelf) and **Semua** (catalog),
a search field, and a bottom bar with storage used + `Reset game`.

## Things a new UI must not do

- Do **not** bundle skin archives into assets. `CatalogAssetTest` and the CI size gate exist to
  stop that: the APK must stay under 50 MB.
- Do **not** call `Installer` with a hand-built `SkinScript`; get it from `api.shelf()/catalog()`.
- Do **not** run install/restore on the main thread — Shizuku calls and network range reads block.
- Do **not** assume `Shelf` has every script: the full catalog is `api.catalog()`.
