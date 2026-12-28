# CurseForge — à corriger sur la page `pattern-access-limit`

Audit de la page CurseForge du 28 décembre 2026 (page en ligne : https://www.curseforge.com/minecraft/mc-mods/pattern-access-limit). Les textes de description à recoller sont dans `docs/curseforge-description.html` / `docs/curseforge-description.txt` ; les changelogs des portages sont ci-dessous.

- ✅ Les 8 fichiers sont présents : `patternlimit-1.5.0.jar` (1.21.1) + les 7 portages `patternlimit-1.5.0-mc<mc>.jar` (1.20.5, 1.20.6, 1.21, 26.1.2, 26.2, 26.3, 26.4.1).
- ✅ Galerie : 8 images.
- ⚠️ **Description encore ancienne** : elle ne mentionne pas la commande `/aepattern hideabove`, ni `/aepattern scan`, ni le second slider, et affiche encore « Version 1.4.1 was tested… », « Forge 1.20.1 is not supported yet », une seule version de jeu (1.21.1). Il faut recoller `docs/curseforge-description.html` (ou `docs/curseforge-description.txt`), mis à jour pour la 1.5.0 et les portages.
- ⚠️ **Résumé court** (sidebar) : « Slider, config file, admin commands, 22 languages. » → proposition :
  `Raises AE2's Pattern Access Terminal limit above the hard-coded 128 (128–16384, up to 32704 with confirmation). Limit + hideAbove sliders, /aepattern commands, tooltips, Jade. NeoForge ports for 1.20.5–26.4.1.`
- ⚠️ **Relations : 0 dépendance** (« This mod has no dependencies »). Ajouter :
  - **Required dependency :** Applied Energistics 2 — https://www.curseforge.com/minecraft/mc-mods/applied-energistics-2
  - **Optional dependency :** Jade — https://www.curseforge.com/minecraft/mc-mods/jade
  - Idéalement, ajouter aussi AE2 (required) et Jade (optional) sur chaque fichier (section « Related Projects » / dépendances du fichier).
- ⚠️ **Type des fichiers portages** : ils apparaissent en **R / Release** (comme la 1.21.1). Les passer en **Beta** si le dashboard le permet, pour rester cohérent avec Modrinth (les portages n'ont pas été testés avec un vrai transfert >128 patterns).
- ⚠️ **Changelog des portages** : ils affichent actuellement le changelog de la 1.21.1 (« Tested in multiplayer on … 1.21.1 »). Utiliser les changelogs ci-dessous à la place.
- ⚠️ **1.20.5** : préciser dans le changelog (et la description) que ce portage exige **NeoForge 20.5.0-beta à 20.5.13-beta** (testé sur 20.5.10-beta) car AE2 18.0.1-alpha plante sur 20.5.14+.

## Changelogs par fichier de portage (à coller dans « What's new »)

### 1.20.5 — `patternlimit-1.5.0-mc1.20.5.jar`

```
### NeoForge port for Minecraft 1.20.5 (AE2 18.0.1-alpha) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 1.20.5 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 18.0.1-alpha.
- Requires NeoForge 20.5.0-beta to 20.5.13-beta (tested on 20.5.10-beta): AE2 18.0.1-alpha crashes on NeoForge 20.5.14-beta or newer.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 1.20.6 — `patternlimit-1.5.0-mc1.20.6.jar`

```
### NeoForge port for Minecraft 1.20.6 (AE2 18.1.3-alpha) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 1.20.6 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 18.1.3-alpha.
- Tested with NeoForge 20.6.144 + AE2 18.1.3-alpha.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 1.21 — `patternlimit-1.5.0-mc1.21.jar`

```
### NeoForge port for Minecraft 1.21 (AE2 19.0.19-beta) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 1.21 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 19.0.19-beta.
- Tested with NeoForge 21.0.167 + AE2 19.0.19-beta.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 26.1.2 — `patternlimit-1.5.0-mc26.1.2.jar`

```
### NeoForge port for Minecraft 26.1.2 (AE2 26.1.16-beta) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 26.1.2 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 26.1.16-beta.
- Tested with NeoForge 26.1.2.130 + AE2 26.1.16-beta.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 26.2 — `patternlimit-1.5.0-mc26.2.jar`

```
### NeoForge port for Minecraft 26.2 (AE2 26.2.1-alpha) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 26.2 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 26.2.1-alpha.
- Tested with NeoForge 26.2.0.95 + AE2 26.2.1-alpha.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 26.3 — `patternlimit-1.5.0-mc26.3.jar`

```
### NeoForge port for Minecraft 26.3 (AE2 26.3.3-alpha) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 26.3 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 26.3.3-alpha.
- Tested with NeoForge 26.3.0.119 + AE2 26.3.3-alpha.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```

### 26.4.1 — `patternlimit-1.5.0-mc26.4.1.jar`

```
### NeoForge port for Minecraft 26.4.1 (AE2 26.4.1-alpha) - Beta

- NeoForge port of Pattern Access Limit 1.5.0 for Minecraft 26.4.1 (beta).
- Same features as 1.21.1: config screen with limit + hideAbove sliders, /aepattern limit|hideabove|scan|status|reload, two-step high-limit confirmation, server->client sync, item tooltip and optional Jade integration, 22 languages.
- Fixes AE2's 128-entry PatternAccessTerminalPacket cap (ByteBufCodecs.map(..., 128)), present in AE2 26.4.1-alpha.
- Tested with NeoForge 26.4.1.7-beta + AE2 26.4.1-alpha.
- Runtime-tested in dev (2026-12-28): dedicated-server boot with both mixins applied, all /aepattern commands incl. high-limit confirmation and reload, client startup with the config screen rendered and the Jade plugin loaded. Live >128-pattern transfer validated on the 1.21.1 build only.
```
