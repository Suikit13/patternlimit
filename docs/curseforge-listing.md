# CurseForge — fiche de publication (Pattern Access Limit 1.5.1)

CurseForge n'a **pas d'API publique** pour créer un projet ou uploader un fichier : tout se fait manuellement dans le navigateur avec ton compte CurseForge.
Ce document contient tous les champs prêts à copier/coller.

## Fichiers à uploader

| Élément | Fichier (dans le dépôt) | Notes |
|---|---|---|
| Le mod | `build/libs/patternlimit-1.5.1.jar` (215 057 octets) | Même contenu que la release GitHub v1.5.1 |
| Portages NeoForge (beta) | `versions/<mc>/build/libs/patternlimit-1.5.1-mc<mc>.jar` pour `1.20.5`, `1.20.6`, `1.21`, `26.1.2`, `26.2`, `26.3`, `26.4.1` | Uploader un fichier séparé par version de jeu (Release type : Beta) ; mêmes fonctionnalités, testés serveur + client en dev le 2026-12-28 |
| Captures (galerie) | `docs/gallery/*.png` (7 captures 1280×720) | À uploader dans l'onglet Gallery / Images de CurseForge |
| L'icône | `icon.png` (512×512, PNG transparent) | Dérivée des textures AE2 → CC BY-NC-SA 3.0 (voir section Licence) |
| Description | ce document, sections « Description » ci-dessous | Markdown ou texte |
| Changelog | section « Changelog 1.5.1 » ci-dessous | À coller dans le champ changelog du fichier |

## Champs du projet

| Champ | Valeur |
|---|---|
| Nom du projet | `Pattern Access Limit` |
| Slug souhaité | `pattern-access-limit` (ou `patternlimit` s'il est libre) |
| Résumé (EN, court) | `Raises AE2's Pattern Access Terminal slot limit from 128 to a configurable value (128-16384, or up to 32704 with admin confirmation). Config screen (limit + hideAbove sliders), config file, /aepattern commands (limit, hideabove, scan, status, reload), 22 languages.` |
| Jeu | Minecraft |
| Type de projet | Mods |
| Version de jeu | 1.21.1 (release principal) + 1.20.5, 1.20.6, 1.21, 26.1.2, 26.2, 26.3, 26.4.1 (portages beta, si CurseForge propose ces versions dans le formulaire) |
| Mod loader | NeoForge |
| Catégorie principale (Main Category) | `Addons > Applied Energistics 2` (recommandé : sous-catégorie dédiée aux addons AE2, là où les joueurs AE2 la trouvent ; `Utility & QoL` ou `Server Utility` acceptables si une seule catégorie) |
| Catégories secondaires (Additional) | `Utility & QoL` + `Server Utility` (si le formulaire les accepte) ; éviter le simple `Addon` générique quand `Addons > Applied Energistics 2` est disponible |
| Type de release (fichier) | Release |
| Licence (projet) | MIT (Code et documentation) — préciser dans la description que l'icône est sous CC BY-NC-SA 3.0 |
| Source | https://github.com/Suikit13/patternlimit |
| Issues | https://github.com/Suikit13/patternlimit/issues |
| Site / Changelog | https://github.com/Suikit13/patternlimit/blob/main/CHANGELOG.md |
| Environnement | Client : Required — Serveur : Required (le mod est requis des deux côtés au-delà de 128 patterns) |

### Dépendances (Relations)

- **Required dependency :** Applied Energistics 2 — https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2
- **Optional dependency :** Jade — https://www.curseforge.com/minecraft/mc-mods/jade (intégration tooltip optionnelle)

### Version du fichier

| Champ | Valeur |
|---|---|
| Nom du fichier (display name) | `Pattern Access Limit 1.5.1` |
| Version | `1.5.1` |
| Release type | Release |
| Game version | 1.21.1 |
| Mod loader | NeoForge |
| Dépendance de fichier | Applied Energistics 2 (required), Jade (optional) |

## Description (à coller dans CurseForge)

> ⚠️ **L'éditeur de description CurseForge n'interprète pas le Markdown** (les `#`, `##`, ``` et `**` s'affichent tels quels).
> Utilise l'un des deux fichiers prévus pour CurseForge :
> - **`docs/curseforge-description.html`** : ouvre-le dans un navigateur (double-clic), `Ctrl+A` puis `Ctrl+C`, et colle dans l'éditeur CurseForge → le texte arrive formaté (titres, listes, tableau, bloc de code).
> - **`docs/curseforge-description.txt`** : version texte brut sans symboles Markdown (titres, puces « • »), à coller si le copier-coller riche ne passe pas.
>
> La version Markdown ci-dessous reste la source pour Modrinth (qui, lui, rend le Markdown).

### Source Markdown (pour Modrinth / référence)

```markdown
# Pattern Access Limit

**Raises Applied Energistics 2's Pattern Access Terminal slot limit from the hard-coded 128 to a configurable value (128–16384, default 2048 — or up to 32704 with admin confirmation).**

A small NeoForge 1.21.1 utility mod for AE2 networks where a single pattern container holds more than 128 patterns — for example the **InsaneAE Quantum CPU** (1620 slots) or **Insane Pattern Provider**, or any other addon that exposes a large pattern inventory to the ME Pattern Access Terminal.

## The problem

AE2 19.2.x caps the Pattern Access Terminal update packet at **128 entries**. Opening the **ME Pattern Access Terminal** makes the server send every non-empty pattern slot of each visible pattern container in one packet. If one container holds more than 128 patterns, encoding fails and you are disconnected:

```
Failed to encode packet 'clientbound/minecraft:custom_payload'
Caused by: java.lang.RuntimeException: Failed encoding custom payload ae2:pattern_access_terminal:
io.netty.handler.codec.EncoderException: 184 elements exceeded max size of: 128
```

There is no AE2 config option for this limit and it is still hard-coded upstream. The error does **not** happen at world load and your world is not corrupted — it only happens when the Pattern Access Terminal is opened.

## Features

- **Configurable limit** — default **2048**, normal range **128–16384**, read at encode time (applies immediately, no restart).
- **In-game config screen** — Mods → Pattern Access Limit → Config: two sliders for the limit (128–16384) and `hideAbove` (0–32704, 0 = disabled) — singleplayer / integrated server host. On a remote server the screen shows the server's limit and `hideAbove` read-only (synced automatically).
- **Config file** — `config/patternlimit-common.toml`: `maxPatterns` and optional `hideAbove` (hide containers with more than N patterns from the terminal; 0 = disabled).
- **Admin commands** (permission level 2 / console / singleplayer owner):
  - `/aepattern limit` — show the current limit
  - `/aepattern limit <value>` — set & save (128–16384)
  - `/aepattern limit reset` — back to 2048
  - `/aepattern limit auto` — normal maximum (16384)
  - `/aepattern limit confirm` (or `/aepattern confirm`) — apply a pending high limit (> 16384) within 60 seconds
  - `/aepattern hideabove [<value> | off]` — hide containers with more than N patterns (0–32704), saved and synced to clients
  - `/aepattern scan [radius]` — list pattern containers around you (default 32, max 128 blocks) with counts and flags
  - `/aepattern status` — limit, `hideAbove`, last blocked container, pending high limit
  - `/aepattern reload` — re-read the config file and re-sync clients
- **High limits (> 16384, up to 32704) require confirmation:** `/aepattern limit <value>` only stores a pending request (60 s lifetime) with a warning; `/aepattern limit confirm` (or `/aepattern confirm`) must be run afterwards to apply it.
- **`hideAbove` in game:** `/aepattern hideabove <value>` hides containers holding more than N patterns from the terminal (saved immediately and synced to clients, also a Hide above slider in the config screen); `/aepattern hideabove off` disables it.
- **Container scan & lowering warning:** `/aepattern scan [radius]` lists pattern containers around you (default 32, max 128 blocks) with counts and flags `[exceeds limit]` / `[hidden by hideAbove]`. When you lower the limit below containers near you, `/aepattern limit` warns you right away (largest container, count) so you don't discover it by getting disconnected.
- **Clear diagnostics:** a container that is too large triggers a readable message to the player (container name, pattern count, limit) and a server log entry with container, position, count and limit — instead of a cryptic netty error.
- **Tooltips:** current limit on AE2's ME Pattern Access Terminal item; optional **Jade** tooltip on pattern containers (`Patterns: X (limit: Y)`).
- **22 languages** — English, 简体中文, हिन्दी, Español, Français, العربية, Português (Brasil), Русский, Bahasa Indonesia, Deutsch, 日本語, Türkçe, தமிழ், 繁體中文 (香港), Tiếng Việt, Filipino, 한국어, فارسی, Italiano, ไทย, ಕನ್ನಡ, Polski.
- **No blocks, items, recipes or world data** — safe to add or remove at any time.
- Works with every AE2 addon: the limit applies to the Pattern Access Terminal itself.

## Requirements

| Component | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.169 or newer (tested on 21.1.268) |
| Applied Energistics 2 | 19.2.0 or newer (tested on 19.2.20) |

**The mod is required on both server and clients** when a container exceeds 128 patterns. A client without the mod keeps AE2's original 128-entry decoder and will be disconnected from the terminal (`DecoderException`). Modded clients accept up to 32704 entries regardless of their own configured value.

## Installation

1. Download the jar from the Files tab.
2. Put it in the `mods` folder of your game profile and/or server.
3. Restart the game/server.

## Configuration & commands

- **Singleplayer:** Mods → Pattern Access Limit → Config, drag the Limit slider (128–16384) and the Hide above slider (0–32704, 0 = disabled), or edit `config/patternlimit-common.toml`.
- **Dedicated server:** the server's config and commands are authoritative; the client screen is read-only and shows the server's limit and `hideAbove`.
  - `/aepattern limit 4096` → set to 4096 and save
  - `/aepattern limit 20000` then `/aepattern limit confirm` → confirmed high limit (up to 32704) within 60 seconds
  - `/aepattern hideabove 128` / `/aepattern hideabove off` → hide containers above 128 patterns / disable hiding
  - `/aepattern scan 32` → list pattern containers around you with their pattern counts
  - `/aepattern status` / `/aepattern reload` → diagnostics / re-read config and re-sync clients
- Recommended server values: **2048–4096**. Very high values sync a very large list to every player who opens the terminal.
- `hideAbove` example: `/aepattern hideabove 128` (or `hideAbove = 128` in the file) hides any container holding more than 128 patterns from the Pattern Access Terminal (its patterns still craft normally).

## Server admins / security notes

- The modified packet is **clientbound only** (server → client). No serverbound packet, menu or pattern-move logic is touched; AE2 stays server-authoritative, so raising the entry cap does not create a duplication path.
- The limit is controlled by the server config/commands; clients cannot raise the server limit. The only new network message is an optional server → client payload with two integers (displayed limit and `hideAbove`), on an optional versioned channel.
- Decoding is bounded to 32704 entries; normal limits stay ≤ 16384.
- If an admin lowers the limit below a container's pattern count, opening the terminal disconnects the player with the clear message (and logs details); or use `/aepattern hideabove <value>` to hide huge containers from the terminal.

## How it works

A Mixin redirects the `ByteBufCodecs.map(..., 128)` call in `PatternAccessTerminalPacket`'s static initializer to a dynamic codec (`DynamicSlotsCodec`). Encoding checks the live configured limit; decoding uses the same map codec with a hard maximum of 32704. The wire format is identical to AE2's — only the maximum number of entries changes. A second mixin on `PatternAccessTermMenu` pre-checks full updates (clean disconnect + logs) and implements the optional `hideAbove` filter. Non-fatal injectors: if AE2 internals change, warnings are logged instead of crashing the game.

## Compatibility and limitations

- Targets AE2 19.2.x's `PatternAccessTerminalPacket` and `PatternAccessTermMenu` (verified with AE2 19.2.20). A future AE2 or Minecraft update that changes these classes will require a mod update.
- Verified with InsaneAE 1.21.1-1.1.2 (Quantum CPU with 190 patterns) on NeoForge 21.1.268; optional Jade integration against Jade 15.10.x.
- Do not combine with another mod that patches the same `PatternAccessTerminalPacket` codec.
- Forge 1.20.1 is not supported yet.

## ⚠️ Testing status

**Version 1.5.1 adds only performance and packaging improvements over 1.5.0; the 1.5.0 feature set was tested in multiplayer** on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with a client running Jade 15.10.6: commands (`limit`, `hideabove`, `scan`, `status`, high-limit confirmation, out-of-range rejection), server-to-client sync (limit + `hideAbove`, item tooltip, Jade overlay), the config screen (two sliders in singleplayer, read-only server values) and the two-step high-limit confirmation all work. Singleplayer works too. Versions 1.3.0 and 1.4.0 were only verified on a dedicated server (commands, config reload, mixin application) and not in multiplayer on those builds. Please report any issue on GitHub.

## Links

- Source & issues: https://github.com/Suikit13/patternlimit
- Releases: https://github.com/Suikit13/patternlimit/releases
- Changelog: https://github.com/Suikit13/patternlimit/blob/main/CHANGELOG.md

## Icon and license

- **Code and documentation:** MIT © 2026 Suikit.
- **Icon:** derived from Applied Energistics 2 textures — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — licensed under CC BY-NC-SA 3.0 (https://creativecommons.org/licenses/by-nc-sa/3.0/). The icon is distributed under CC BY-NC-SA 3.0 (attribution, non-commercial, share-alike) and is not covered by the MIT license of the rest of the project.

Not affiliated with or endorsed by Applied Energistics 2, NeoForge or InsaneAE.
```

## Changelog 1.5.1 (à coller dans le champ changelog du fichier)

```markdown
### Changed
- Performance (no behaviour change): the Pattern Access Terminal full-update pre-check and the `hideAbove` filter skip scanning containers whose inventory size cannot exceed the threshold; `hideAbove` is cached; `/aepattern scan` no longer copies chunk block-entity maps; config screen sliders debounce server sync while dragging (flushed on close).
- Smaller jar: icon recompressed losslessly (171 KB → 141 KB; jars ~215 KB).
- Sources shared by all 8 projects moved to `shared/`; same features as 1.5.0.

### Testing status
- Version 1.5.1 brings only performance and packaging improvements over 1.5.0. Dedicated-server command test on 1.21 (`status`, `limit`, `hideabove`, `scan`, high-limit confirmation) and the 8-project CI build passed; the feature set is unchanged from 1.5.0 (tested in multiplayer).
```

## Changelog 1.5.0 (archive)

```markdown
### Added
- **`hideAbove` in game:** new `/aepattern hideabove [<value> | off]` command (permission 2, saved and synced to clients), plus a second **Hide above** slider (0–32704, 0 = disabled) on the config screen. On remote servers the config screen now also shows the server's `hideAbove`.
- **`/aepattern scan [radius]`:** lists pattern containers around the command source (default radius 32, max 128 blocks) with their pattern count and flags `[exceeds limit]` / `[hidden by hideAbove]`.
- **Lowering warning:** `/aepattern limit` (and `reset`/`auto`/`confirm`) warns when visible containers within 32 blocks hold more patterns than the new limit, naming the largest one.

### Changed
- Server → client sync payload extended to `limit` + `hideAbove` (channel version 2, optional: mismatched client versions simply skip the sync).
- 10 new strings translated into all 22 languages; gallery screenshots added.

### Testing status
- Tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with Jade 15.10.6: commands, limit + hideAbove sync, config screen, tooltips and Jade overlay all work.
```

## Changelog 1.4.1 (archive)

```markdown
### Fixed
- Jade integration config translation: added the missing `config.jade.plugin_patternlimit.container_patterns` translation in all 22 supported languages. Fixes the dev-environment assertion when the title screen opens with Jade installed and shows a proper label in Jade's plugin configuration screen.

### Testing status
- Tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with Jade 15.10.6: admin commands, server-to-client limit sync, item tooltip, Jade overlay and the two-step high-limit confirmation all work.
```

## Changelog 1.4.0 (archive)

```markdown
### Added
- High limits above 16384 now require a two-step confirmation: `/aepattern limit <value>` accepts up to 32704 but only stores a pending request (60 s, with warning); `/aepattern limit confirm` (or `/aepattern confirm`) must be run to apply it. `/aepattern status` reports pending/confirmed high limits.
- Config screen shows a read-only "Confirmed high limit" message when the local value is above 16384.
- 3 new strings translated into all 22 supported languages.

### Changed
- Decode cap raised from 16384 to 32704 (absolute maximum; highest multiple of 64 fitting a SHORT slot index). Normal limits stay 128–16384.
- Config `maxPatterns` / `hideAbove` ranges extended to 32704; tab completion adds 20480, 24576, 28672, 32704.

### Testing status
- Versions 1.3.0 and 1.4.0 have not been tested in multiplayer. Singleplayer works; dedicated-server commands/config/mixins were verified on NeoForge 21.1.268 / AE2 19.2.20, but multiplayer client-side features (remote config screen, limit sync, multiplayer tooltips/Jade) could not be verified yet because no server was available.
```

## Étapes sur CurseForge (résumé)

1. Se connecter sur https://authors.curseforge.com/ (tableau de bord auteur) → **Create Project** (ou « Submit a Mod » depuis CurseForge).
2. Choisir **Minecraft** → **Mods** → remplir les champs du tableau ci-dessus (nom, slug, résumé, **Main Category : `Addons > Applied Energistics 2`**, catégories additionnelles `Utility & QoL` / `Server Utility`, licence MIT, liens GitHub).
3. Dans l'éditeur de description : coller le Markdown de la section « Description » (ou passer l'éditeur en Markdown ; sinon coller en texte).
4. Uploader l'icône `icon.png` et le fichier `patternlimit-1.5.1.jar` avec les champs de la section « Version du fichier » (1.21.1, NeoForge, Release, changelog 1.5.1). Ajouter aussi les 7 captures de `docs/gallery/` dans la galerie CurseForge.
   - **Portages (optionnel mais recommandé)** : uploader chaque `versions/<mc>/build/libs/patternlimit-1.5.1-mc<mc>.jar` comme fichier séparé avec la version de jeu correspondante (`1.20.5`, `1.20.6`, `1.21`, `26.1.2`, `26.2`, `26.3`, `26.4.1`), loader **NeoForge**, release type **Beta**, dépendance requise **Applied Energistics 2** (et **Jade** en optionnel). Préciser pour 1.20.5 : NeoForge 20.5.0-beta à 20.5.13-beta (testé sur 20.5.10-beta), car AE2 18.0.1-alpha plante sur 20.5.14+.
   - Les jars portent des noms distincts (`patternlimit-1.5.1-mc<mc>.jar`) pour éviter les collisions de noms sur GitHub et dans le dossier `mods`.
5. Ajouter les relations : **Applied Energistics 2** en dépendance requise, **Jade** en dépendance optionnelle.
6. Publier / soumettre à validation CurseForge (la review peut prendre quelques heures à quelques jours pour un nouveau projet).
7. Une fois la page en ligne, me communiquer l'URL CurseForge pour l'ajouter au README et à la page Modrinth.
