# Changelog

## 1.5.1 — 2026-12-29

### Changed
- **Performance (no behaviour change):** the Pattern Access Terminal full-update pre-check and the `hideAbove` filter now skip scanning a container's slots when its inventory size cannot exceed the threshold; `hideAbove` is cached alongside `maxPatterns`; `/aepattern scan` no longer copies each chunk's block-entity map; the config screen's sliders debounce server sync while dragging (at most one sync every 4 ticks, flushed on close).
- **Smaller jar:** project icon recompressed losslessly (171 KB → 141 KB; jars ≈ 215 KB instead of 244 KB).
- **Maintenance:** code and resources identical across all 8 projects (root + 7 ports) now live in `shared/` (7 Java classes, `patternlimit.mixins.json`, 22 language files) and are included by every Gradle project; no behaviour change, same features as 1.5.0.

### Testing status
- Version 1.5.1 brings only performance and packaging improvements over 1.5.0. Dedicated-server command test on 1.21 (`status`, `limit`, `hideabove`, `scan`, high-limit confirmation) and the 8-project CI build passed; the feature set is unchanged from 1.5.0 (tested in multiplayer).

## 1.5.0 — 2026-12-28

### Added
- **`hideAbove` in game:** new `/aepattern hideabove [<value> | off]` command (permission 2, saved and synced to clients), plus a second **Hide above** slider (0–32704, 0 = disabled) on the config screen. On remote servers the config screen now also shows the server's `hideAbove`.
- **`/aepattern scan [radius]`:** lists pattern containers around the command source (default radius 32, max 128 blocks) with their pattern count and flags `[exceeds limit]` / `[hidden by hideAbove]`.
- **Lowering warning:** `/aepattern limit` (and `reset`/`auto`/`confirm`) warns when visible containers within 32 blocks hold more patterns than the new limit, naming the largest one.

### Changed
- Server → client sync payload extended to `limit` + `hideAbove` (channel version 2, optional: mismatched client versions simply skip the sync).
- 10 new strings translated into all 22 languages; gallery screenshots added to the README and docs.

### Testing status
- Version 1.5.0 was tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with a client running Jade 15.10.6: `limit`, `hideabove`, `scan`, `status`, high-limit confirmation, limit + `hideAbove` sync, config screen (two sliders / server-managed values), tooltips and Jade overlay all work.

## 1.4.1 — 2026-12-28

### Fixed
- **Jade integration config translation:** added the missing `config.jade.plugin_patternlimit.container_patterns` translation in all 22 languages. Fixes the dev-environment assertion `Missing config translation: config.jade.plugin_patternlimit.container_patterns` when the title screen opens with Jade installed, and shows a proper label in Jade's plugin configuration screen.

## 1.4.0 — 2026-12-27

### Added
- **Two-step confirmation for high limits (> 16384):** `/aepattern limit <value>` now accepts values up to the absolute maximum **32704**. Values above the normal maximum (16384) are not applied directly: the command prints a warning (huge packets, client memory/bandwidth) and stores a pending request for 60 seconds. Only `/aepattern limit confirm` (or `/aepattern confirm`) within that window applies the high limit. Pending requests are cleared by any normal limit change/reset/reload or on expiry; `/aepattern status` shows pending requests and highlights confirmed high limits.
- **`/aepattern confirm`** alias for `/aepattern limit confirm`.
- Config screen shows a read-only "Confirmed high limit" message when the local value is above 16384.
- 3 new strings translated into all 22 languages (`confirm.required`, `confirm.none`, `screen.high_limit`).

### Changed
- Decode cap raised from 16384 to **32704** (absolute maximum; highest multiple of 64 that fits in a SHORT slot index). Normal limits stay 128–16384.
- Config `maxPatterns` / `hideAbove` ranges extended to 32704 for confirmed/uncommon values.
- Tab completion adds 20480, 24576, 28672, 32704.

### Testing status
- ⚠️ **Versions 1.3.0 and 1.4.0 have not been tested in multiplayer.** Singleplayer works (tested in-game on NeoForge 21.1.268 / AE2 19.2.20); dedicated-server commands, config reload and mixin application were verified on a dedicated server, but multiplayer client-side features (read-only config screen on a remote server, server→client limit sync, multiplayer tooltips / Jade) could not be verified yet because no server was available.

## 1.3.0 — 2026-12-27

### Added
- **Admin commands:** `/aepattern limit reset` (back to 2048), `/aepattern limit auto` (maximum 16384), `/aepattern status` (limit, `hideAbove`, last container blocked by the limit), `/aepattern reload` (re-read config and re-sync clients).
- **Readable overflow diagnosis:** `PatternAccessTermMenu.sendFullUpdate` is pre-checked; instead of a cryptic netty `EncoderException`, the player is disconnected with a clear translated message (container name, pattern count, limit) and the server log records the container name, dimension/position, count and limit.
- **Server → client limit sync:** optional `patternlimit:sync_limit` play payload; modded clients see the server limit read-only in the config screen and in tooltips; `/aepattern limit` changes are broadcast immediately. Clients without the mod are unaffected (optional channel).
- **`hideAbove` config option** (`config/patternlimit-common.toml`, default `0` = disabled): containers holding more than N patterns are hidden from the Pattern Access Terminal via a `PatternAccessTermMenu.isVisible` hook.
- **Tooltips:** current limit on AE2's `ME Pattern Access Terminal` item (`ItemTooltipEvent`) and an optional **Jade** block component on pattern containers (`Patterns: X (limit: Y)`).
- **Mod list metadata:** `logoFile = icon.png`, `authors`, `displayURL`, `issueTrackerURL` in `neoforge.mods.toml`; `icon.png` bundled in the jar.
- **Build & distribution:** Gradle build (`build.gradle`, `settings.gradle`, Gradle 8.14 wrapper) using ModDevGradle 2.0.152, NeoForge 21.1.268, AE2 19.2.20 (Maven Central) and Jade (Modrinth Maven, compile-only); GitHub Actions workflows for CI builds (`build.yml`) and tag-driven GitHub releases (`release.yml`); GitHub issue templates.
- **Docs:** Troubleshooting section and updated README/README.fr/store listing.
- **Translations:** 5 new strings translated into all 22 languages (server-managed screen label, config-screen hint, overflow disconnect message, item tooltip, container tooltip).

### Changed
- Mixin config now uses non-fatal injectors (`"required": false`, `"injectors.defaultRequire": 0`): if AE2 internals change, warnings are logged and the game keeps running instead of crashing.
- Config screen shows a read-only message when connected to a remote server, and a hint about the server command; in singleplayer the slider still edits the local config and broadcasts the change.

## 1.2.0 — 2026-12-27

### Added
- Translations for 20 additional languages (22 languages in total):
  `zh_cn` (简体中文), `zh_hk` (繁體中文, 香港), `hi_in` (हिन्दी), `es_es` (Español), `ar_sa` (العربية),
  `pt_br` (Português – Brasil), `ru_ru` (Русский), `id_id` (Bahasa Indonesia), `de_de` (Deutsch),
  `ja_jp` (日本語), `tr_tr` (Türkçe), `ta_in` (தமிழ்), `vi_vn` (Tiếng Việt), `fil_ph` (Filipino),
  `ko_kr` (한국어), `fa_ir` (فارسی), `it_it` (Italiano), `th_th` (ไทย), `kn_in` (ಕನ್ನಡ), `pl_pl` (Polski).
  Translation of all mod strings: config screen, slider, reset button, `/aepattern limit` feedback.

### Notes
- No code changes; only language files (`assets/patternlimit/lang/*.json`) were added.
- Locales not shipped by Minecraft Java 1.21.1 (e.g. Bengali, Urdu, Marathi, Telugu, Hausa, Swahili) cannot be selected in-game and are therefore not included.

## 1.1.0 — 2026-12-27

First public release.

### Added
- Admin command `/aepattern limit [<value>]`:
  - `/aepattern limit` shows the current limit.
  - `/aepattern limit <value>` sets the limit (128–16384, rounded to a multiple of 64), saves it to the server config and applies immediately.
  - Requires permission level 2 (operators, console) or the owner of a singleplayer world.
  - Tab completion for common values.
- English and French translations for the command feedback.
- Bounded decoding: the slot map decoder is now capped at 16384 entries (was unbounded), so a remote count can never trigger an unbounded allocation.
- Error message now mentions `/aepattern limit`.

### Changed
- Version bumped to 1.1.0 (config and existing `maxPatterns` values are unchanged).

## 1.0.0 — 2026-12-27

Initial version.

### Added
- Mixin redirecting `PatternAccessTerminalPacket`'s slot codec to `DynamicSlotsCodec`, raising AE2's hard-coded 128-entry limit to a configurable value.
- Config option `maxPatterns` in `config/patternlimit-common.toml` (default 2048, range 128–16384, step 64).
- In-game configuration screen with a slider (Mods → Pattern Access Limit → Config) and a "Reset to default (2048)" button.
- `en_us` and `fr_fr` translations.
