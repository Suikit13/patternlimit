# Pattern Access Limit

<img src="icon.png" width="140" alt="Pattern Access Limit icon">

**Raises Applied Energistics 2's Pattern Access Terminal limit from the hard-coded 128 to a configurable value (128–16384, default 2048).**

A small NeoForge 1.21.1 utility mod for AE2 networks that contain a single pattern container with more than 128 patterns — for example the **Quantum CPU** (1620 pattern slots) or **Insane Pattern Provider** from InsaneAE, or any other addon that exposes a large pattern inventory to the ME Pattern Access Terminal.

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
- Default: **2048**. Allowed range: **128–16384**, rounded to a multiple of 64 (same as the in-game slider).
- If a container still exceeds the configured limit, the connection is closed with a clear message telling you the count, the current limit, and how to raise it.

## Features

- In-game config screen with a **slider** (Mods → Pattern Access Limit → Config) — useful in singleplayer and on the host of an integrated server.
- Config file: `config/patternlimit-common.toml` (`maxPatterns`).
- Server admin command: **`/aepattern limit [<value>]`** for dedicated servers.
- Translated into **22 languages** (see [Languages](#languages)).
- No blocks, items, recipes or world data are added; the mod can be added or removed at any time without affecting your saves.
- Works with any AE2 addon — the limit applies to the Pattern Access Terminal itself, not to a specific addon.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.169 or newer (tested on 21.1.268) |
| Applied Energistics 2 | 19.2.0 or newer (tested on 19.2.20) |

**The mod is required on both server and clients** when a container exceeds 128 patterns. A client without the mod still uses AE2's original 128-entry decoder and will be disconnected from the terminal (`DecoderException`) on a network that sends more than 128 patterns. Clients that have the mod accept up to 16384 entries regardless of their own configured value.

## Installation

1. Download `patternlimit-<version>.jar` from the [Releases](../../releases) page.
2. Put it in the `mods` folder of your game profile and/or server.
3. Restart the game/server.

Adding or removing the mod does not require any world migration.

## Configuration

### In-game slider (singleplayer / integrated server)

Title screen → **Mods** → **Pattern Access Limit** → **Config**. Drag the slider between 128 and 16384; the value is saved when you close the screen and applies immediately. The **Reset to default (2048)** button restores 2048.

On a **dedicated server**, the slider only edits your own local config file; the server uses its own config and command (below).

### Config file

`config/patternlimit-common.toml` (game directory for singleplayer/LAN host, server directory for dedicated servers):

```toml
maxPatterns = 2048
```

### Admin command

```
/aepattern limit              → shows the current server limit
/aepattern limit <value>      → sets the limit (128–16384) and saves it to the server config
```

- Values that are not a multiple of 64 are rounded to the closest multiple and the message tells you the requested value.
- Out-of-range values are rejected (`Integer must not be less than 128` / `must not be more than 16384`).
- Tab completion suggests common values (128, 256, 512, 1024, 2048, 4096, 8192, 16384).
- The new value applies immediately to the next Pattern Access Terminal update.
- **Permissions:** permission level 2 (operators, e.g. `/op`, and the server console). The owner of a singleplayer world can also use it even when cheats are disabled. Regular players do not see the command and cannot change the limit.

## How it works

`PatternAccessTerminalPacket` builds its slot map codec in its static initializer with `ByteBufCodecs.map(..., 128)`. This mod uses a Mixin `@Redirect` on that `ByteBufCodecs.map(...)` call and returns `DynamicSlotsCodec` instead:

- `encode`: checks `slots.size()` against the live configured limit, then delegates to the standard map codec with the same key codec (`SHORT` → slot index) and value codec (`ItemStack.OPTIONAL_STREAM_CODEC`).
- `decode`: delegates to the standard map codec with a hard maximum of 16384 — the count comes from the network and is never used unbounded for memory allocation.

The packet format is identical to AE2's; only the maximum entry count changes. No serverbound packet, menu, slot validation or inventory logic is modified.

## Server admin / security notes

- The modified packet is **clientbound only** (server → client). The mod adds no client → server packet and does not touch AE2's pattern move logic (`doAction`, `quickMovePattern`), which stays server-authoritative and validated by AE2. Raising the entry cap does not create a duplication path.
- The limit is controlled by the server's own config/command; clients cannot raise the server limit.
- The command requires permission level 2 and the value is bounded to 128–16384.
- The decoded entry count is bounded to 16384 (prevents a malicious server from forcing an unbounded allocation on the client).
- Recommended values for servers: **2048–4096**. Very high values (e.g. 16384) sync a very large list to every player who opens the terminal, which can produce large packets and client-side memory/bandwidth usage.
- If an admin lowers the limit below the number of patterns in a container, opening the terminal on that network will disconnect again for that container (with the clear message described above).

## Languages

All mod strings (config screen, slider, reset button and `/aepattern limit` feedback) are translated into 22 languages — the most spoken languages among those supported by Minecraft Java:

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

- Targets AE2 19.2.x's `PatternAccessTerminalPacket` (verified with AE2 19.2.20). If a future AE2 or Minecraft version changes that class, the mod will need an update.
- Verified working with InsaneAE 1.21.1-1.1.2 (Quantum CPU with 190 patterns) on NeoForge 21.1.268.
- Do not install it together with another mod that patches the same `PatternAccessTerminalPacket` codec.
- The in-game slider modifies only the local config; on dedicated servers use `/aepattern limit` or the server config.

## Building

Requirements: JDK 21+ and the libraries of a NeoForge 1.21.1 + AE2 19.2.20 installation.

`build.ps1` is a small Windows/PowerShell helper that compiles the sources with `javac` against the jars found in the Modrinth App library folder and packages `build/libs/patternlimit-<version>.jar`. Adjust the `$javac` path and the `$libs` / `$profile` paths at the top of the script to match your setup.

Project layout:

```
src/main/java/com/suikito/patternlimit/
  PatternLimitMod.java              mod entry point (config, command, client setup)
  PatternLimitConfig.java           ModConfigSpec, value bounds, save helpers
  DynamicSlotsCodec.java            dynamic encode limit + bounded decode
  PatternLimitCommand.java          /aepattern limit
  mixin/PatternAccessTerminalPacketMixin.java   @Redirect on ByteBufCodecs.map(...)
  client/ClientSetup.java           registers the config screen
  client/PatternLimitConfigScreen.java          slider screen
src/main/resources/
  META-INF/neoforge.mods.toml
  patternlimit.mixins.json
  assets/patternlimit/lang/en_us.json
  assets/patternlimit/lang/fr_fr.json
```

## Changelog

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

## License

- **Code and documentation:** [MIT](LICENSE) © 2026 Suikit.
- **Project icon (`icon.png`):** derived from Applied Energistics 2 textures — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — licensed under [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). The icon is distributed under the same CC BY-NC-SA 3.0 license (attribution, non-commercial, share-alike) and is not covered by the MIT license of the rest of the project.

Not affiliated with or endorsed by Applied Energistics 2, NeoForge, InsaneAE or any other addon.
