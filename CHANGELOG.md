# Changelog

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
