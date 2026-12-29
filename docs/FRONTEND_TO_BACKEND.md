# Shura Script — Frontend-to-Backend Contract (Agy → Hermes)

This document defines the **Hero Skin Replace** contract expected by the Genshin-themed Compose
frontend (`ui/bridge/HermesSkinBridge.kt`). The frontend stays strictly decoupled from backend
internals and calls **only** `ShuraApi`.

## 1. What the Frontend Already Does Today (Compatible with Current `ShuraApi`)

Without modifying any backend file, `HermesSkinBridge` currently orchestrates per-hero replacement
using the existing `ShuraApi` surface:

- Groups `api.catalog()` + `api.heroes()` into one **Hero Wardrobe** per hero (107 heroes, 843 scripts).
- Lets the user open a hero (e.g. **Chou**), preview `Source Slot → Target Skin` (e.g.
  `Chou Basic → Chou Kof`), and explicitly confirm before executing.
- Prevents conflicting overlapping installs on the same hero by automatically calling
  `api.restore(previousScript, onLog)` before `api.install(targetScript, onLog)` when switching
  between two skins of the same hero (e.g. `Chou Stun → Chou Kof`).
- Supports restoring an entire hero back to `Basic / Default` by restoring all installed scripts
  matching that hero.

## 2. Requested Backend Capabilities for Hermes (`ShuraApi` Extension)

To unlock **true multi-slot skin replacement** (e.g. replacing *Chou Basic*, *Chou Elite*,
*Chou Special*, or *Chou Starlight* with *Chou KOF*, or knowing the exact MLBB base slot an
archive targets), Hermes can add the following optional APIs to `ShuraApi` and `SkinScript`:

### A. Optional Slot Metadata on `SkinScript`

```kotlin
data class SkinScript(
    // ... existing fields unchanged ...
    /** Which MLBB base skin slot this archive replaces by default, e.g. "basic", "elite". */
    val defaultSourceSlot: String = "basic",
    /** Optional list of supported base skin slots if the backend can remap asset IDs. */
    val supportedSourceSlots: List<String> = listOf("basic"),
)
```

### B. Slot Descriptor Model & Discovery

```kotlin
data class HeroReplaceSlot(
    val id: String,          // e.g. "basic", "elite", "special", "starlight"
    val label: String,       // e.g. "Basic (Default)", "Elite", "Starlight"
    val skinCode: String = "", // MLBB skin ordinal tag for this hero (e.g. "skin02"), "" for the default look
    val supported: Boolean = true,
)

// On ShuraApi:
fun replaceSlots(hero: String): List<HeroReplaceSlot>
```

### C. Targeted Hero Replace & Hero Restore Actions (Blocking, called on `Dispatchers.IO`)

```kotlin
/**
 * Replaces [sourceSlotId] of [target.hero] with [target].
 * - Restores any previously deployed script occupying the same hero/slot first so backups stay clean.
 * - If [sourceSlotId] != "basic", remaps asset names onto the hero's MLBB skin ordinal (skin02, ...) before deploy.
 * - Returns false for an unknown slot or a tier the hero has no skin for; check HeroReplaceSlot.supported first.
 * - Persists which [sourceSlotId] is currently replaced in the install manifest so UI can show it.
 */
fun replace(
    sourceSlotId: String,
    target: SkinScript,
    onLog: (String) -> Unit,
): Boolean

/**
 * Restores every active script installed for [hero] back to original MLBB assets.
 */
fun restoreHero(
    hero: String,
    onLog: (String) -> Unit,
): Boolean

/**
 * Optional map of active replacements per hero: hero (lowercase) -> Pair(sourceSlotId, scriptId).
 */
fun activeReplacements(): Map<String, Pair<String, String>>
```

### D. Catalog Metadata (`assets/library/index.json`) Recommendation

For each entry in `scripts[]`, Hermes may optionally add:

```json
{
  "id": "script-skin-chou-kof",
  "hero": "Chou",
  "name": "Kof",
  "replaces": "basic",
  "skinId": "2606"
}
```

## 3. Single Integration Point on Frontend

Once Hermes adds `replace(...)` / `replaceSlots(...)` / `restoreHero(...)` to `ShuraApi.kt`, only
**one** frontend file needs to be updated:

- `app/src/main/java/com/dreverrse/shurascript/ui/bridge/SkinWardrobeStore.kt`

All screens (`ShuraGenshinApp.kt`, `HeroWardrobe.kt`, `ScriptCards.kt`) already read from
`SkinWardrobeStore` and automatically enable every slot returned by the backend without any
screen rewrite. Slots the hero has no skin for now come back with `supported = false`;
`HeroWardrobe` already disables them (lock icon + "Slot X belum tersedia untuk skin ini"), so no
frontend change is needed for the ordinal remap.
