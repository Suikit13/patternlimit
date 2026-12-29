# Pattern Access Limit

[![Modrinth](https://img.shields.io/badge/Modrinth-Pattern%20Access%20Limit-00AF5C)](https://modrinth.com/mod/patternlimit) [![CurseForge](https://img.shields.io/badge/CurseForge-Pattern%20Access%20Limit-F16436)](https://www.curseforge.com/minecraft/mc-mods/pattern-access-limit)

<img src="icon.png" width="140" alt="Pattern Access Limit icon">

**Raises Applied Energistics 2's Pattern Access Terminal limit from the hard-coded 128 to a configurable value (128–16384, default 2048).**

A small NeoForge 1.21.1 utility mod for AE2 networks that contain a single pattern container with more than 128 patterns — for example the **Quantum CPU** (1620 pattern slots) or **Insane Pattern Provider** from InsaneAE, or any other addon that exposes a large pattern inventory to the ME Pattern Access Terminal.

> **Other Minecraft versions:** the main jar targets **NeoForge 1.21.1**. Separate jars for **1.20.5, 1.20.6, 1.21, 26.1.2, 26.2, 26.3 and 26.4.1** (the other versions whose AE2 builds have the same 128-entry cap) are in [`versions/`](versions/README.md) — see [Supported versions](#supported-versions).

---

## The problem

AE2 19.2.x caps the Pattern Access Terminal update packet at **128 entries**:

```java
// appeng/core/network/clientbound/PatternAccessTerminalPacket.java
private static final StreamCodec<...> SLOTS_STREAM_CODEC = ByteBufCodecs
        .map(Int2ObjectOpenHashMap::new, ByteBufCodecs.SHORT.map(Short::intValue, Integer::shortValue),
                ItemStack.OPTIONAL_STREAM_CODEC, 128);
```

When you open the **ME Pattern Access Terminal**, the server sends every non-empty pattern slot of each visible pattern container in a single packet. If one container holds more than 128 patterns, encoding fails and you are disconnected:

```
Failed to encode packet 'clientbound/minecraft:custom_payload'
Caused by: java.lang.RuntimeException: Failed encoding custom payload ae2:pattern_access_terminal:
io.netty.handler.codec.EncoderException: 184 elements exceeded max size of: 128
    at appeng.core.network.clientbound.PatternAccessTerminalPacket.write(PatternAccessTerminalPacket.java:75)
```

There is no AE2 config option for this limit, and it is still hard-coded to `128` in upstream AE2 (checked on the `main` branch, December 2026). The error does **not** happen at world load and your world is not corrupted — it only happens when the Pattern Access Terminal menu is opened.

## What this mod does

- Redirects the `SLOTS_STREAM_CODEC` construction in `PatternAccessTerminalPacket` to a dynamic codec (`DynamicSlotsCodec`). The wire format is unchanged; only the maximum number of entries is configurable.
- The limit is read at **encode time**, so changing it applies immediately — no game restart needed.
- Default: **2048**. Normal range: **128–16384** (slider and `/aepattern limit <value>`), rounded to a multiple of 64. Values above 16384 up to the absolute maximum **32704** are reserved for server operators and only apply after the two-step confirmation `/aepattern limit <value>` then `/aepattern limit confirm` within 60 seconds.
- If a container still exceeds the configured limit, the terminal update is blocked cleanly: the player gets a readable message (container name, count, limit) and the server log records the container and its position (also available in `/aepattern status`).

## Features

- In-game config screen with **two sliders** (Mods → Pattern Access Limit → Config): the limit (128–16384) and **`hideAbove`** (0–32704, 0 = disabled) — singleplayer and integrated server host. On a remote server the screen shows the server's limit and `hideAbove` (read-only, synced automatically).
- Config file: `config/patternlimit-common.toml` (`maxPatterns`, `hideAbove`).
- Server admin commands: **`/aepattern limit [<value> | reset | auto | confirm]`**, **`/aepattern hideabove [<value> | off]`**, **`/aepattern scan [radius]`**, **`/aepattern confirm`**, **`/aepattern status`**, **`/aepattern reload`**.
- **Confirmed high limit:** values above 16384 (up to 32704) are never applied directly — `/aepattern limit <value>` stores a pending request and a second command `/aepattern limit confirm` (within 60 s) is required to apply it, with a clear warning about huge packets and client memory usage.
- **`hideAbove` in game:** `/aepattern hideabove <value>` hides containers holding more than N patterns from the terminal (saved immediately and synced to clients); `/aepattern hideabove off` disables it. Useful for servers that prefer hiding huge containers over raising the limit.
- **Container scan & lowering warning:** `/aepattern scan [radius]` lists pattern containers around you (default radius 32, max 128) with their pattern count, flagging containers that exceed the limit or are hidden by `hideAbove`. When you lower the limit below containers near you, `/aepattern limit` warns you right away (largest container, count) so you don't discover it by getting disconnected.
- Clear diagnostics: a container that is too large never produces a cryptic netty error — the player sees a readable message and the server logs the container name, position, pattern count and current limit.
- Tooltip line on AE2's **ME Pattern Access Terminal** item showing the current limit, plus an optional **Jade** tooltip on pattern containers (`Patterns: X (limit: Y)`).
- Project icon shown in the NeoForge Mods list.
- Translated into **22 languages** (see [Languages](#languages)).
- No blocks, items, recipes or world data are added; the mod can be added or removed at any time without affecting your saves.
- Works with any AE2 addon — the limit applies to the Pattern Access Terminal itself, not to a specific addon.

## Supported versions

Pick the jar matching your Minecraft version (the main jar is the 1.21.1 release):

| Minecraft | NeoForge | AE2 (NeoForge) | Jar | Status |
|---|---|---|---|---|
| 1.20.5 | 20.5.0-beta – 20.5.13-beta (tested 20.5.10-beta) | 18.0.1-alpha | `patternlimit-1.5.1-mc1.20.5.jar` | beta — server + client tested |
| 1.20.6 | 20.6.144+ | 18.1.3-alpha | `patternlimit-1.5.1-mc1.20.6.jar` | beta — server + client tested |
| 1.21 | 21.0.167+ | 19.0.19-beta | `patternlimit-1.5.1-mc1.21.jar` | beta — server + client tested |
| 1.21.1 | 21.1.169+ (tested 21.1.268) | 19.2.0+ (tested 19.2.20) | `patternlimit-1.5.1.jar` | release — fully tested (incl. live >128 transfer, AE2WTLib, Jade) |
| 26.1.2 | 26.1.2.130+ | 26.1.16-beta | `patternlimit-1.5.1-mc26.1.2.jar` | beta — server + client tested |
| 26.2 | 26.2.0.95+ | 26.2.1-alpha | `patternlimit-1.5.1-mc26.2.jar` | beta — server + client tested |
| 26.3 | 26.3.0.119+ | 26.3.3-alpha | `patternlimit-1.5.1-mc26.3.jar` | beta — server + client tested |
| 26.4.1 | 26.4.1.3-beta+ (tested 26.4.1.7-beta) | 26.4.1-alpha | `patternlimit-1.5.1-mc26.4.1.jar` | beta — server + client tested |

- **Minecraft 1.20.1–1.20.4** (AE2 15.x–17.x on Forge/NeoForge) are **not affected** by the 128-entry cap (those AE2 versions use an uncapped VarInt count), so no port is needed. Forge 1.21.1 has no AE2 build; AE2 19.x for 1.21.1 is NeoForge only.
- **1.20.5 caveat:** AE2 18.0.1-alpha still references `TickEvent.ServerTickEvent`, which NeoForge removed in 20.5.14-beta; use a NeoForge 20.5.0-beta to 20.5.13-beta build (tested on 20.5.10-beta). This port is built with NeoGradle 7.1.39 because the 20.5 line has no ModDevGradle metadata; all other ports and the root project use ModDevGradle.
- **Port testing status:** each port was run on 2026-12-28 in a dev dedicated server (mod + AE2 loaded, both mixins applied, `/aepattern status|limit|hideabove|scan|reload` and high-limit confirmation exercised) and a dev client (config screen rendered, Jade plugin loaded) against the AE2 build listed above. The live >128-pattern terminal transfer was validated on 1.21.1 (190 patterns with AE2WTLib); the ports share the same mixin/codec code and are marked **beta** while their AE2 builds are alpha/beta.
- Ports are built from [`versions/<mc>`](versions/README.md); see [Building](#building).

## Gallery

| | |
|---|---|
| <img src="docs/gallery/config-slider.png" width="420" alt="In-game config screen with limit and hideAbove sliders"><br>**In-game config** — limit and `hideAbove` sliders. | <img src="docs/gallery/config-server.png" width="420" alt="Server-managed config screen"><br>**Server-managed** — limit and `hideAbove` synced from the server (read-only). |
| <img src="docs/gallery/jade.png" width="420" alt="Jade tooltip on an ME Pattern Provider"><br>**Jade tooltip** — pattern count and current limit on pattern containers. | <img src="docs/gallery/tooltip.png" width="420" alt="Item tooltip on the ME Pattern Access Terminal"><br>**Item tooltip** — current limit on the ME Pattern Access Terminal item. |
| <img src="docs/gallery/commands-scan.png" width="420" alt="Admin commands: status, scan and hideabove"><br>**Admin commands** — `status`, `scan` and `hideabove`. | <img src="docs/gallery/commands-pending.png" width="420" alt="Pending high limit in chat"><br>**High limit confirmation** — `/aepattern limit 25000` waits for `/aepattern limit confirm`. |
| <img src="docs/gallery/commands-confirmed.png" width="420" alt="High limit confirmed in chat"><br>**High limit confirmed** — the new limit is applied and synced to clients. | |

## Requirements (1.21.1 release jar)

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.169 or newer (tested on 21.1.268) |
| Applied Energistics 2 | 19.2.0 or newer (tested on 19.2.20) |

**The mod is required on both server and clients** when a container exceeds 128 patterns. A client without the mod still uses AE2's original 128-entry decoder and will be disconnected from the terminal (`DecoderException`) on a network that sends more than 128 patterns. Clients that have the mod accept up to 32704 entries regardless of their own configured value.

## Installation

1. Download `patternlimit-<version>.jar` from the [Releases](../../releases) page.
2. Put it in the `mods` folder of your game profile and/or server.
3. Restart the game/server.

Adding or removing the mod does not require any world migration.

## Configuration

### In-game sliders (singleplayer / integrated server)

Title screen → **Mods** → **Pattern Access Limit** → **Config**. Two sliders: **Limit** (128–16384) and **Hide above** (0–32704, 0 = disabled). Values are saved when you close the screen and apply immediately; the **Reset to default (2048)** button restores the limit to 2048 (`hideAbove` is kept).

On a **dedicated server**, the config screen shows the limit and `hideAbove` sent by the server (read-only); the server's own config file and `/aepattern` commands are authoritative. The local file is only used in singleplayer and when hosting a LAN world.

### Config file

`config/patternlimit-common.toml` (game directory for singleplayer/LAN host, server directory for dedicated servers):

```toml
maxPatterns = 2048
# 0 = disabled. Containers with more than N patterns are hidden from the Pattern Access Terminal.
hideAbove = 0
```

- `maxPatterns`: maximum number of non-empty patterns per container that the Pattern Access Terminal may sync. Normal range 128–16384 (default 2048, slider). Values above 16384 up to 32704 are high limits: in game they are only accepted through the two-step admin confirmation (`/aepattern limit <value>` then `/aepattern limit confirm`). Editing the server file directly is of course still possible for the server owner.
- `hideAbove`: optional. When greater than 0, any pattern container holding more than this number of patterns is hidden from the Pattern Access Terminal (its patterns still craft normally; range 0–32704). Useful for servers that prefer hiding huge containers over raising the limit.

Both options are reloaded automatically when the file changes on disk; `/aepattern reload` re-reads them and re-syncs connected clients.

### Admin commands

```
/aepattern limit              → shows the current server limit
/aepattern limit <value>      → sets the limit (128–16384) and saves it to the server config
                                (above 16384 up to 32704: only stores a pending request)
/aepattern confirm            → (see below) applies a pending high limit (> 16384) within 60 seconds
/aepattern limit confirm      → alias: applies the pending high limit within 60 seconds
/aepattern limit reset        → resets the limit to the default (2048) and clears any pending request
/aepattern limit auto         → uses the normal maximum (16384) and clears any pending request
/aepattern hideabove          → shows the current hideAbove value
/aepattern hideabove <value>  → hides containers with more than <value> patterns (0–32704), saves and syncs
/aepattern hideabove off      → disables hiding (same as 0)
/aepattern scan [radius]      → lists pattern containers around you (default 32, max 128 blocks)
/aepattern status             → limit, hideAbove setting, last blocked container and pending high-limit request
/aepattern reload             → re-reads the config file and re-syncs connected clients
```

- Values that are not a multiple of 64 are rounded to the closest multiple and the message tells you the requested value.
- Out-of-range values are rejected (`Integer must not be less than 128` / `must not be more than 32704`).
- **High limits (> 16384, up to 32704):** `/aepattern limit 20000` does **not** apply the value immediately. It prints a warning (huge packets, client memory/bandwidth) and stores a pending request for 60 seconds; only `/aepattern limit confirm` within that window applies it. The request is cleared by any normal limit change/reset/reload or when it expires. `/aepattern status` shows a pending request and highlights a confirmed high limit. Use `/aepattern confirm` or `/aepattern limit confirm` to confirm.
- Tab completion suggests common values (128, 256, 512, 1024, 2048, 4096, 8192, 16384, 20480, 24576, 28672, 32704).
- **`hideAbove` command:** `/aepattern hideabove <value>` sets the threshold (0–32704, exact value, no rounding), saves it to `config/patternlimit-common.toml` and pushes it to connected clients; `/aepattern hideabove off` disables it. `hideAbove` and the limit are independent.
- **`/aepattern scan [radius]`:** scans loaded chunks around the command source (default radius 32 blocks, max 128, 3D distance) and lists pattern containers (`PatternContainer` block entities) sorted by pattern count, with coordinates and flags `[exceeds limit]` / `[hidden by hideAbove]`. Read-only; shows up to 10 containers holding patterns.
- **Lowering warning:** when `/aepattern limit <value>` (including `reset`, `auto`, `confirm`) is run by a player, the same 32-block scan runs: if visible containers now hold more patterns than the new limit, a red warning tells you how many and which largest container — opening the terminal on them would disconnect players.
- The new value applies immediately to the next Pattern Access Terminal update and is pushed to every connected modded client (config screen / tooltips update).
- **Permissions:** permission level 2 (operators, e.g. `/op`, and the server console). The owner of a singleplayer world can also use it even when cheats are disabled. Regular players do not see the command and cannot change the limit.

## How it works

`PatternAccessTerminalPacket` builds its slot map codec in its static initializer with `ByteBufCodecs.map(..., 128)`. This mod uses a Mixin `@Redirect` on that `ByteBufCodecs.map(...)` call and returns `DynamicSlotsCodec` instead:

- `encode`: checks `slots.size()` against the live configured limit, then delegates to the standard map codec with the same key codec (`SHORT` → slot index) and value codec (`ItemStack.OPTIONAL_STREAM_CODEC`).
- `decode`: delegates to the standard map codec with a hard maximum of 32704 (the highest multiple of 64 that fits in a SHORT slot index) — the count comes from the network and is never used unbounded for memory allocation. Normal limits stay ≤ 16384; higher values are only set after the server-side two-step confirmation.

The packet format is identical to AE2's; only the maximum entry count changes. No serverbound packet, menu, slot validation or inventory logic is modified.

A second mixin targets AE2's `PatternAccessTermMenu`:

- `sendFullUpdate`: before AE2 builds the full update packet, the visible pattern containers are checked against the limit. If one is too large, the player is disconnected with a clear translated message (name, pattern count, limit) and the server log records the container, its position and the limit. This replaces the cryptic netty `EncoderException` disconnect.
- `isVisible`: implements the optional `hideAbove` filter.

The mixin config uses non-fatal injectors (`defaultRequire: 0`): if a future AE2 update renames or removes these internals, the mod logs warnings and stays loaded instead of crashing the game — update the mod to restore the fix.

A tiny optional server → client payload (`patternlimit:sync_limit`, channel version 2) sends the server's limit and `hideAbove` to modded clients for display purposes only. It is registered as an optional channel, so clients without the mod (or with a different payload version) simply do not receive the sync.

## Server admin / security notes

- The modified packet is **clientbound only** (server → client). The mod adds no client → server packet and does not touch AE2's pattern move logic (`doAction`, `quickMovePattern`), which stays server-authoritative and validated by AE2. Raising the entry cap does not create a duplication path.
- The limit is controlled by the server's own config/command; clients cannot raise the server limit.
- The commands require permission level 2 and values are bounded (limit 128–32704, hideAbove 0–32704); `/aepattern scan` only reads loaded block entities around the command source.
- The decoded entry count is bounded to 32704 (prevents a malicious server from forcing an unbounded allocation on the client).
- Recommended values for servers: **2048–4096**. Very high values (e.g. 16384) sync a very large list to every player who opens the terminal, which can produce large packets and client-side memory/bandwidth usage.
- If an admin lowers the limit below the number of patterns in a container, opening the terminal on that network disconnects the player with the clear message described above (and logs the details for admins). Alternatively set `hideAbove` to hide huge containers from the terminal while keeping them functional.
- The optional limit-sync payload is server → client only; it carries two integers (limit and hideAbove) and cannot change anything on the server. The channel is versioned (v2): mismatched client versions simply skip the sync.

## Troubleshooting

- **"… exceeded max size of: 128" / `Failed to encode packet 'clientbound/minecraft:custom_payload'`**: the mod is not loaded on the server (or the configured limit is 128 / too low). Install the mod on the server and check `/aepattern status`. Clients that open the terminal with more than 128 patterns also need the mod.
- **"Pattern container 'X' has N patterns, exceeding the server limit of M"**: the server limit is below that container's pattern count. Raise it with `/aepattern limit <value>` (or `/aepattern limit auto`), or hide the container with `/aepattern hideabove <value>`.
- **Players are disconnected when opening the terminal after an AE2 update**: check `latest.log` for `patternlimit` mixin warnings — the mod's non-fatal injectors keep the game running but the fix may need a mod update for the new AE2 version.
- **The config screen is read-only on a server**: that's expected — it displays the server's limit; only the server config / admin commands can change it.

## Languages

All mod strings (config screen with limit and `hideAbove` sliders, reset button and `/aepattern limit` / `hideabove` / `scan` feedback) are translated into 22 languages — the most spoken languages among those supported by Minecraft Java:

| # | Language | Locale |
|---|---|---|
| 1 | English | `en_us` |
| 2 | 简体中文 (Mandarin) | `zh_cn` |
| 3 | हिन्दी (Hindi) | `hi_in` |
| 4 | Español (Spanish) | `es_es` |
| 5 | Français (French) | `fr_fr` |
| 6 | العربية (Arabic) | `ar_sa` |
| 7 | Português – Brasil (Portuguese) | `pt_br` |
| 8 | Русский (Russian) | `ru_ru` |
| 9 | Bahasa Indonesia (Indonesian) | `id_id` |
| 10 | Deutsch (German) | `de_de` |
| 11 | 日本語 (Japanese) | `ja_jp` |
| 12 | Türkçe (Turkish) | `tr_tr` |
| 13 | தமிழ் (Tamil) | `ta_in` |
| 14 | 繁體中文 – 香港 (Cantonese / Traditional Chinese) | `zh_hk` |
| 15 | Tiếng Việt (Vietnamese) | `vi_vn` |
| 16 | Filipino | `fil_ph` |
| 17 | 한국어 (Korean) | `ko_kr` |
| 18 | فارسی (Persian) | `fa_ir` |
| 19 | Italiano (Italian) | `it_it` |
| 20 | ไทย (Thai) | `th_th` |
| 21 | ಕನ್ನಡ (Kannada) | `kn_in` |
| 22 | Polski (Polish) | `pl_pl` |

The Minecraft client automatically picks the translation matching its selected language; no configuration is needed. Some of the world's most spoken languages (Bengali, Urdu, Marathi, Telugu, Hausa, Swahili, …) have no selectable locale in Minecraft Java 1.21.1 and are therefore not included. Translations are best-effort; corrections are welcome via issues or pull requests.

## Compatibility and limitations

- ✅ **Testing status — version 1.5.0 was tested in multiplayer** on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with a client running Jade 15.10.6: commands (`limit`, `hideabove`, `scan`, `status`, high-limit confirmation, out-of-range rejection), server→client sync (limit + `hideAbove`, item tooltip, Jade overlay), the config screen (two sliders in singleplayer, read-only server values) and the two-step high-limit confirmation all work. Singleplayer works too. Versions 1.3.0 and 1.4.0 were only verified on a dedicated server (commands, config reload, mixin application) and not in multiplayer on those builds. Please report any issue on GitHub. All seven NeoForge ports (1.20.5, 1.20.6, 1.21, 26.1.2–26.4.1) were runtime-tested in dev on 2026-12-28: dedicated-server boot with both mixins applied, every `/aepattern` command (including confirmation and reload), and client startup with the config screen rendered; the live >128-pattern terminal transfer was not repeated on the ports (only on 1.21.1). Version 1.5.1 brings only performance and packaging improvements (no feature change) and passed the 1.21 dedicated-server command test and the 8-project CI build.
- Targets AE2 19.2.x's `PatternAccessTerminalPacket` and `PatternAccessTermMenu` (verified with AE2 19.2.20). If a future AE2 or Minecraft version changes those classes, the mod will need an update (non-fatal mixins: see [How it works](#how-it-works)).
- Verified working with InsaneAE 1.21.1-1.1.2 (Quantum CPU with 190 patterns) on NeoForge 21.1.268. Jade integration tested against Jade 15.10.x API (`Patterns: X (limit: Y)` line on pattern containers).
- Do not install it together with another mod that patches the same `PatternAccessTerminalPacket` codec.
- Minecraft 1.20.1–1.20.4 (AE2 15.x–17.x) have no 128-entry cap and need no port; Forge 1.21.1 has no AE2 build (AE2 19.x for 1.21.1 is NeoForge only).
- The in-game slider modifies only the local config; on dedicated servers the screen is read-only and the `/aepattern` commands / server config are used.

## Building

Requirements: JDK 21 for the root project and the 1.20.5–1.21 ports; the 26.x ports also need a JDK 25 toolchain detected by Gradle (Gradle wrapper included; NeoForge ModDevGradle handles Minecraft/AE2 dependencies, NeoGradle is used for 1.20.5).

```bash
./gradlew build                        # root 1.21.1 jar: build/libs/patternlimit-<version>.jar
./gradlew runServer                    # optional: test server
./gradlew runClient                    # optional: test client

# Ports (same wrapper, separate Gradle projects in versions/<mc>)
./gradlew -p versions/1.20.6 build     # -> versions/1.20.6/build/libs/patternlimit-<version>-mc1.20.6.jar
./gradlew -p versions/26.4.1 build     # -> versions/26.4.1/build/libs/patternlimit-<version>-mc26.4.1.jar
```

- `./gradlew build` resolves NeoForge 21.1.268, Minecraft 1.21.1 and Applied Energistics 2 19.2.20 (Maven Central) automatically.
- For 26.x ports, install JDK 25 and make it detectable by Gradle (`org.gradle.java.installations.paths=...` in `~/.gradle/gradle.properties`, or `org.gradle.java.installations.fromEnv`); see [versions/README.md](versions/README.md).
- `build.ps1` is kept as a lightweight Windows/PowerShell alternative that compiles with `javac` against a local Modrinth App installation (adjust the paths at the top of the script).
- GitHub Actions workflows (`.github/workflows/build.yml` and `release.yml`) build the root jar and all ports on pushes/PRs, and attach all jars to GitHub releases when a `v*` tag is pushed.

Project layout:

```
shared/src/main/java/com/suikito/patternlimit/   (shared by root + all ports)
  DynamicSlotsCodec.java            dynamic encode limit + bounded decode
  PatternLimitScanner.java          pattern container scan around a position
  PatternLimitState.java            logger + last blocked container (overflow) diagnostics
  mixin/PatternAccessTerminalPacketMixin.java   @Redirect on ByteBufCodecs.map(...)
  mixin/PatternAccessTermMenuMixin.java         full-update pre-check + hideAbove filter
  client/ClientLimitState.java      client copy of the server's limit and hideAbove
  client/PatternLimitJadePlugin.java            optional Jade plugin (only loaded with Jade)
shared/src/main/resources/
  patternlimit.mixins.json
  assets/patternlimit/lang/*.json   (22 languages)
src/main/java/com/suikito/patternlimit/         (1.21.1 root; per-version copies in versions/<mc>/)
  PatternLimitMod.java              mod entry point (config, network, command, client setup)
  PatternLimitConfig.java           ModConfigSpec (maxPatterns, hideAbove), bounds, save/reload helpers
  PatternLimitCommand.java          /aepattern limit|hideabove|scan|status|reload
  PatternLimitNetwork.java          server -> client sync (limit + hideAbove, optional payload)
  SyncLimitPayload.java             sync payload + stream codec
  PatternLimitUtil.java             pattern counting, hidden-container check, container description
  client/ClientSetup.java           registers the config screen and item tooltip
  client/PatternLimitConfigScreen.java          limit + hideAbove sliders / server-managed screen
  client/PatternLimitTooltip.java               tooltip line on the ME Pattern Access Terminal item
  client/PatternContainerProvider.java          Jade block component ("Patterns: X (limit: Y)")
src/main/resources/
  META-INF/neoforge.mods.toml
```

## Changelog

### 1.5.1

- **Performance (no behaviour change):** terminal full-update pre-check and `hideAbove` filter skip scanning containers whose inventory size cannot exceed the threshold; `hideAbove` is cached; `/aepattern scan` no longer copies chunk block-entity maps; config screen sliders debounce server sync while dragging (flushed on close).
- Icon recompressed losslessly (171 KB → 141 KB; jars ~215 KB).
- Sources identical across all 8 projects moved to `shared/` (7 Java classes, mixins config, 22 language files); every Gradle project includes them.

### 1.5.0

- **`hideAbove` in game:** new `/aepattern hideabove [<value> | off]` command (permission 2, saved and synced to clients), plus a second **Hide above** slider (0–32704, 0 = disabled) on the config screen. On remote servers the config screen now also shows the server's `hideAbove`.
- **`/aepattern scan [radius]`:** lists pattern containers around the command source (default radius 32, max 128 blocks) with their pattern count and flags `[exceeds limit]` / `[hidden by hideAbove]`.
- **Lowering warning:** `/aepattern limit` (and `reset`/`auto`/`confirm`) now warns when visible containers within 32 blocks hold more patterns than the new limit, naming the largest one.
- Server → client sync payload extended to `limit` + `hideAbove` (channel version 2, optional: mismatched client versions simply skip the sync).
- 10 new strings translated into all 22 languages; gallery screenshots added to the README and docs.
- **NeoForge ports** for Minecraft 1.20.5, 1.20.6, 1.21 and 26.1.2–26.4.1 in [`versions/`](versions/README.md) (beta, same 1.5.0 features adapted to each API): 1.20.5 uses NeoGradle, the others ModDevGradle; jars are named `patternlimit-1.5.1-mc<version>.jar`.

### 1.4.1

- Fixed Jade integration config translation (`config.jade.plugin_patternlimit.container_patterns`) in all 22 languages — fixes a dev-environment assertion on the title screen with Jade installed and shows a proper label in Jade's plugin config screen.

### 1.4.0

- **High limits above 16384 require confirmation:** `/aepattern limit <value>` accepts up to 32704, but values above the normal maximum (16384) are not applied directly — a warning is shown and the operator must confirm with `/aepattern limit confirm` (or `/aepattern confirm`) within 60 seconds. Pending requests are cleared by any normal change/reset/reload or on expiry; `/aepattern status` reports them.
- Decode cap raised to 32704 (absolute maximum, highest multiple of 64 that fits a SHORT slot index); normal limits stay 128–16384.
- Config screen shows a read-only "confirmed high limit" message when the local value is above 16384.
- 3 new strings translated into all 22 languages.
- ⚠️ **Testing status:** versions 1.3.0 and 1.4.0 are **not fully tested** — only dedicated-server commands, config reload and mixin application were verified; client-side features have not been verified in a live client yet.

### 1.3.0

- **Admin tools:** new `/aepattern limit reset`, `/aepattern limit auto`, `/aepattern status`, `/aepattern reload`; `/aepattern status` reports the limit, `hideAbove` and the last container blocked by the limit.
- **Readable diagnosis instead of a cryptic disconnect:** the Pattern Access Terminal full update is pre-checked; on overflow the player receives a clear translated message (container name, pattern count, limit) and the server log records the container, its position and the limit.
- **Server → client limit sync:** modded clients see the server's limit in the config screen (read-only) and tooltips; limit changes are broadcast immediately.
- **`hideAbove` config option:** hide containers with more than N patterns from the Pattern Access Terminal (0 = disabled).
- **Tooltips:** current limit on AE2's ME Pattern Access Terminal item, and an optional **Jade** block tooltip on pattern containers (`Patterns: X (limit: Y)`).
- **Mods list icon:** `logoFile` + metadata (authors, URLs) in `neoforge.mods.toml`, icon bundled in the jar.
- **Resilience:** non-fatal mixin injectors (`defaultRequire: 0`, `required: false`); sort/warnings in log instead of a crash if AE2 internals change.
- **Distribution:** Gradle build (ModDevGradle 2.0.x, Gradle wrapper) + GitHub Actions workflows for builds and tagged releases.
- **Docs:** troubleshooting section, GitHub issue templates, updated store listing. All new UI/command strings translated into the 22 supported languages.

### 1.2.0

- Added translations for 22 languages (see [Languages](#languages)); no code changes.

### 1.1.0

- Public release.
- Admin command `/aepattern limit [<value>]` (permission level 2 / console / singleplayer owner), immediate effect and persistence.
- Decoding capped at 16384 (unbounded before) and clearer error message.
- English and French command translations.

### 1.0.0

- Mixin raising AE2's Pattern Access Terminal limit to a configurable value (default 2048, range 128–16384).
- Config file `config/patternlimit-common.toml`, in-game slider screen, `en_us` / `fr_fr` translations.

## Links

- **Modrinth:** https://modrinth.com/mod/patternlimit
- **CurseForge:** https://www.curseforge.com/minecraft/mc-mods/pattern-access-limit
- **GitHub:** https://github.com/Suikit13/patternlimit

## License

- **Code and documentation:** [MIT](LICENSE) © 2026 Suikit.
- **Project icon (`icon.png`):** derived from Applied Energistics 2 textures — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — licensed under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). The icon is distributed under the same CC BY-NC-SA 3.0 license (attribution, non-commercial, share-alike) and is not covered by the MIT license of the rest of the project.

Not affiliated with or endorsed by Applied Energistics 2, NeoForge, InsaneAE or any other addon.
