# Changelog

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
