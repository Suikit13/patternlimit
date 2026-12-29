# Store listing — Pattern Access Limit (`patternlimit`)

Textes prêts à coller pour Modrinth et CurseForge (v1.5.1). Le README du dépôt reste la référence complète.

## Métadonnées

| Champ | Valeur |
|---|---|
| Nom (EN) | Pattern Access Limit |
| Nom (FR) | Pattern Access Limit (limite du terminal d'accès aux patterns AE2) |
| Slug | `patternlimit` |
| Version | 1.5.1 |
| Licence | MIT (code et documentation) · CC BY-NC-SA 3.0 (icône, dérivée des textures d'AE2 — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al.) |
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.169+ |
| Dépendance | Applied Energistics 2 19.2.0+ (obligatoire) |
| Environnement | Client **et** serveur obligatoires |
| Source | https://github.com/Suikit13/patternlimit |
| Issues | https://github.com/Suikit13/patternlimit/issues |
| Tags (EN) | ae2, applied energistics, applied energistics 2, pattern access terminal, quantum cpu, insaneae, limit, fix, utility, management, neoforge, 1.21.1 |
| Catégories Modrinth | utility, management |
| Catégories CurseForge | Server Utility, Miscellaneous (à confirmer selon l'arborescence CurseForge) |

## Résumé court (EN)

> Raises AE2's Pattern Access Terminal slot limit above the hard-coded 128 to a configurable value (128–16384, default 2048). In-game config screen with limit + hideAbove sliders, config file and `/aepattern` admin commands (limit, hideabove, scan, status, reload).

## Résumé court (FR)

> Relève la limite du Pattern Access Terminal d'AE2, fixée à 128 dans le code d'AE2, jusqu'à 16384 (2048 par défaut) : écran de config en jeu avec sliders limite + hideAbove, fichier de config et commandes admin `/aepattern` (limit, hideabove, scan, status, reload).

## Description longue (EN)

### The problem

AE2 19.2.x caps the Pattern Access Terminal update packet at 128 entries. When you open the ME Pattern Access Terminal, the server sends every non-empty pattern slot of each visible pattern container in one packet. If a single container holds more than 128 patterns — for example the InsaneAE Quantum CPU (1620 slots), the Insane Pattern Provider, or any other addon with a large pattern inventory — encoding fails and you are disconnected:

```
Failed to encode packet 'clientbound/minecraft:custom_payload'
Caused by: java.lang.RuntimeException: Failed encoding custom payload ae2:pattern_access_terminal:
io.netty.handler.codec.EncoderException: 184 elements exceeded max size of: 128
```

There is no AE2 config option for this limit, and it is still hard-coded to 128 upstream. The error does not happen at world load and your world is not corrupted: it only happens when the Pattern Access Terminal is opened.

### What this mod does

Pattern Access Limit replaces the fixed 128 with a configurable limit (default 2048, range 128–16384, step 64). The packet format is identical; only the maximum number of entries changes. The limit is read at encode time, so changes apply immediately without restarting.

### Features

- In-game config screen with **two sliders**: Mods → Pattern Access Limit → Config (singleplayer / integrated server); on a remote server it shows the server's limit and `hideAbove` read-only (synced automatically).
- Config file: `config/patternlimit-common.toml` (`maxPatterns`, optional `hideAbove` to hide huge containers from the terminal).
- Admin commands on dedicated servers: `/aepattern limit` (show), `/aepattern limit <value>` (set & save, 128–16384), `/aepattern limit reset`, `/aepattern limit auto` (16384), `/aepattern limit confirm`, `/aepattern hideabove [<value> | off]`, `/aepattern scan [radius]`, `/aepattern status` (limit, hideAbove, last blocked container, pending high limit), `/aepattern reload` — permission level 2 / console / singleplayer owner, tab completion, limit values rounded to a multiple of 64.
- **High limits (> 16384, up to 32704) require confirmation:** `/aepattern limit <value>` only stores a pending request (60 s lifetime) with a warning; `/aepattern limit confirm` (or `/aepattern confirm`) must be run afterwards to apply it.
- **`hideAbove` in game:** `/aepattern hideabove <value>` hides containers with more than N patterns (saved and synced), `/aepattern hideabove off` disables it; also a Hide above slider in the config screen.
- **`/aepattern scan [radius]` & lowering warning:** lists pattern containers around you (default 32, max 128 blocks) with counts and `[exceeds limit]` / `[hidden by hideAbove]` flags; lowering the limit below nearby containers shows a red warning naming the largest one.
- ✅ **Testing status:** the 1.5.0 feature set was tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with a client running Jade 15.10.6: commands (`limit`, `hideabove`, `scan`, `status`, high-limit confirmation, out-of-range rejection), server→client sync (limit + `hideAbove`, item tooltip, Jade overlay), the config screen (two sliders in singleplayer, read-only server values) and the two-step high-limit confirmation all work. Singleplayer works too. Versions 1.3.0 and 1.4.0 were only verified on a dedicated server (commands, config reload, mixin application) and not in multiplayer on those builds. Please report any issue on GitHub. Version 1.5.1 adds only performance and packaging improvements (no feature change) and passed the 1.21 dedicated-server command test and the 8-project CI build.
- Clear diagnostics: instead of a cryptic netty error, an overflowing container shows a readable translated message to the player and logs the container name, position, pattern count and limit for admins.
- Tooltip line on AE2's ME Pattern Access Terminal item with the current limit; optional Jade tooltip on pattern containers (`Patterns: X (limit: Y)`).
- Project icon shown in the NeoForge Mods list.
- Translated into 22 languages: English, 简体中文, हिन्दी, Español, Français, العربية, Português (Brasil), Русский, Bahasa Indonesia, Deutsch, 日本語, Türkçe, தமிழ், 繁體中文 (香港), Tiếng Việt, Filipino, 한국어, فارسی, Italiano, ไทย, ಕನ್ನಡ, Polski (config screen with limit and hideAbove sliders, `/aepattern limit`/`hideabove`/`scan` feedback).
- No blocks, items, recipes or world data; safe to add or remove at any time.
- Works with every AE2 addon: the limit applies to the Pattern Access Terminal itself.

### Requirements

- Minecraft 1.21.1
- NeoForge 21.1.169+ (tested on 21.1.268)
- Applied Energistics 2 19.2.0+ (tested on 19.2.20)
- The mod is required on both server and clients when a container exceeds 128 patterns. A client without the mod keeps AE2's original 128-entry decoder and will be disconnected from the terminal.

### Configuration

- Singleplayer: Mods → Pattern Access Limit → Config, drag the **Limit** slider (128–16384) and the **Hide above** slider (0–32704, 0 = disabled), or edit `config/patternlimit-common.toml` (`maxPatterns`, `hideAbove`).
- Dedicated server: the server's own config / commands are authoritative; the client screen displays the server's limit and `hideAbove` read-only.
  - `/aepattern limit 4096` → set to 4096 and save
  - `/aepattern limit 20000` then `/aepattern limit confirm` → confirmed high limit (up to 32704) within 60 seconds
  - `/aepattern hideabove 128` / `/aepattern hideabove off` → hide containers above 128 patterns / disable hiding
  - `/aepattern scan 32` → list pattern containers around you with their pattern counts
  - `/aepattern status` / `/aepattern reload` → diagnostics / re-read config and re-sync clients
  - Permissions: permission level 2 (ops and console).
- Recommended server values: 2048–4096. Very high values sync a very large list to every player who opens the terminal.

### How it works

A Mixin redirects the `ByteBufCodecs.map(..., 128)` call in `PatternAccessTerminalPacket`'s static initializer to a dynamic codec. Encoding checks the configured limit; decoding is capped at 32704 so a remote count can never cause an unbounded allocation. No serverbound packet, menu or pattern move logic is modified.

### Compatibility

- Tested with NeoForge 21.1.268, AE2 19.2.20 and InsaneAE 1.21.1-1.1.2 (Quantum CPU with 190 patterns).
- Targets AE2 19.2.x internals; future AE2/Minecraft updates may require a mod update.
- Do not combine with another mod patching the same `PatternAccessTerminalPacket` codec.

### Links

- Source & issues: https://github.com/Suikit13/patternlimit
- Code and documentation: MIT © 2026 Suikit.
- Icon: derived from Applied Energistics 2 textures — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — licensed under CC BY-NC-SA 3.0 (https://creativecommons.org/licenses/by-nc-sa/3.0/). The icon is distributed under CC BY-NC-SA 3.0 and is not covered by the MIT license of the rest of the project.

---

## Description longue (FR)

### Le problème

AE2 19.2.x plafonne le paquet de mise à jour du Pattern Access Terminal à 128 entrées. À l'ouverture du ME Pattern Access Terminal, le serveur envoie tous les slots de patterns non vides de chaque conteneur visible dans un seul paquet. Si un conteneur dépasse 128 patterns — par exemple le Quantum CPU d'InsaneAE (1620 slots), l'Insane Pattern Provider, ou tout autre addon à grand inventaire de patterns — l'encodage échoue et tu es déconnecté :

```
Failed to encode packet 'clientbound/minecraft:custom_payload'
Caused by: java.lang.RuntimeException: Failed encoding custom payload ae2:pattern_access_terminal:
io.netty.handler.codec.EncoderException: 184 elements exceeded max size of: 128
```

Aucune option d'AE2 ne permet de changer cette limite, toujours codée en dur à 128 en amont. L'erreur n'arrive pas au chargement du monde et ton monde n'est pas corrompu : elle ne se produit qu'à l'ouverture du Pattern Access Terminal.

### Ce que fait le mod

Pattern Access Limit remplace le 128 fixe par une limite configurable (2048 par défaut, plage 128–16384, pas de 64). Le format du paquet est identique ; seul le nombre maximum d'entrées change. La limite est lue au moment de l'encodage : les changements s'appliquent immédiatement, sans redémarrage.

### Fonctionnalités

- Écran de configuration en jeu avec **deux sliders** : Mods → Pattern Access Limit → Config (solo / serveur intégré) ; sur un serveur distant il affiche la limite et le `hideAbove` du serveur en lecture seule (synchronisés automatiquement).
- Fichier de config : `config/patternlimit-common.toml` (`maxPatterns`, option `hideAbove` pour masquer les très gros conteneurs du terminal).
- Commandes admin pour serveurs dédiés : `/aepattern limit` (afficher), `/aepattern limit <valeur>` (régler et enregistrer, 128–16384), `/aepattern limit reset`, `/aepattern limit auto` (16384), `/aepattern limit confirm`, `/aepattern hideabove [<valeur> | off]`, `/aepattern scan [rayon]`, `/aepattern status` (limite, hideAbove, dernier conteneur bloqué, limite haute en attente), `/aepattern reload` — permission niveau 2 / console / propriétaire solo, complétion tab, valeurs de limite arrondies au multiple de 64.
- **Limites hautes (> 16384, jusqu'à 32704) soumises à confirmation :** `/aepattern limit <valeur>` enregistre seulement une demande en attente (60 s) avec un avertissement ; `/aepattern limit confirm` (ou `/aepattern confirm`) doit être lancée ensuite pour l'appliquer.
- **`hideAbove` en jeu :** `/aepattern hideabove <valeur>` masque les conteneurs de plus de N patterns (sauvegardé et synchronisé), `/aepattern hideabove off` le désactive ; aussi un slider Masquer au-delà de dans l'écran de config.
- **`/aepattern scan [rayon]` et avertissement à la baisse :** liste les conteneurs de patterns autour de toi (32 par défaut, max 128 blocs) avec leur nombre et les marqueurs `[exceeds limit]` / `[hidden by hideAbove]` ; abaisser la limite sous des conteneurs proches affiche un avertissement rouge nommant le plus gros.
- ✅ **État des tests :** la version 1.5.0 a été testée en multijoueur sur un serveur dédié local (NeoForge 21.1.268 + AE2 19.2.20) avec un client sous Jade 15.10.6 : commandes (`limit`, `hideabove`, `scan`, `status`, confirmation des limites hautes, rejet des valeurs hors limites), synchronisation serveur → client (limite + `hideAbove`, tooltip de l'item, overlay Jade), écran de config (deux sliders en solo, valeurs du serveur en lecture seule) et confirmation en deux étapes fonctionnent. Le solo fonctionne aussi. Les versions 1.3.0 et 1.4.0 n'ont été vérifiées que sur serveur dédié (commandes, rechargement de config, application des mixins) et pas en multijoueur sur ces builds. Merci de signaler tout problème sur GitHub.
- Diagnostic clair : au lieu d'une erreur netty cryptique, un conteneur en dépassement affiche un message lisible et traduit au joueur et logge nom, position, nombre de patterns et limite côté serveur pour les admins.
- Ligne de tooltip sur l'item ME Pattern Access Terminal d'AE2 avec la limite actuelle ; tooltip Jade optionnel sur les conteneurs (`Patterns : X (limite : Y)`).
- Icône du projet affichée dans la liste des mods de NeoForge.
- Traduit en 22 langues : English, 简体中文, हिन्दी, Español, Français, العربية, Português (Brasil), Русский, Bahasa Indonesia, Deutsch, 日本語, Türkçe, தமிழ், 繁體中文 (香港), Tiếng Việt, Filipino, 한국어, فارسی, Italiano, ไทย, ಕನ್ನಡ, Polski (écran de config avec sliders limite et hideAbove, retours de `/aepattern limit`/`hideabove`/`scan`).
- Aucun bloc, item, recette ou donnée de monde ; ajout/retrait sans risque à tout moment.
- Compatible avec tous les addons AE2 : la limite s'applique au Pattern Access Terminal lui-même.

### Prérequis

- Minecraft 1.21.1
- NeoForge 21.1.169+ (testé sur 21.1.268)
- Applied Energistics 2 19.2.0+ (testé sur 19.2.20)
- Le mod est requis côté serveur ET côté clients dès qu'un conteneur dépasse 128 patterns. Un client sans le mod garde le décodeur d'origine d'AE2 (limite 128) et sera déconnecté du terminal.

### Configuration

- Solo : Mods → Pattern Access Limit → Config, déplace le slider **Limite** (128–16384) et le slider **Masquer au-delà de** (0–32704, 0 = désactivé), ou édite `config/patternlimit-common.toml` (`maxPatterns`, `hideAbove`).
- Serveur dédié : la config / les commandes du serveur font foi ; l'écran client affiche la limite et le `hideAbove` du serveur en lecture seule.
  - `/aepattern limit 4096` → régler sur 4096 et sauvegarder
  - `/aepattern limit 20000` puis `/aepattern limit confirm` → limite haute confirmée (jusqu'à 32704) dans les 60 secondes
  - `/aepattern hideabove 128` / `/aepattern hideabove off` → masquer les conteneurs au-delà de 128 patterns / désactiver le masquage
  - `/aepattern scan 32` → lister les conteneurs de patterns autour de toi avec leur nombre de patterns
  - `/aepattern status` / `/aepattern reload` → diagnostics / relire la config et resynchroniser les clients
  - Permissions : niveau 2 (opérateurs et console).
- Valeurs conseillées pour un serveur : 2048–4096. Les valeurs très élevées synchronisent une très grande liste à chaque joueur ouvrant le terminal.

### Fonctionnement

Un Mixin redirige l'appel `ByteBufCodecs.map(..., 128)` de l'initialiseur statique de `PatternAccessTerminalPacket` vers un codec dynamique. L'encodage vérifie la limite configurée ; le décodage est plafonné à 32704 pour qu'un compteur distant ne puisse jamais provoquer une allocation illimitée. Aucun paquet client → serveur, menu ou logique de déplacement de patterns n'est modifié.

### Compatibilité

- Testé avec NeoForge 21.1.268, AE2 19.2.20 et InsaneAE 21.1-1.1.2 (Quantum CPU avec 190 patterns).
- Cible les internes d'AE2 19.2.x ; une future mise à jour d'AE2/Minecraft pourra nécessiter une mise à jour du mod.
- Ne pas combiner avec un autre mod patchant le même codec de `PatternAccessTerminalPacket`.

### Liens

- Source et issues : https://github.com/Suikit13/patternlimit
- Code et documentation : MIT © 2026 Suikit.
- Icône : dérivée des textures d'Applied Energistics 2 — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — sous licence CC BY-NC-SA 3.0 (https://creativecommons.org/licenses/by-nc-sa/3.0/). L'icône est distribuée sous CC BY-NC-SA 3.0 et n'est pas couverte par la licence MIT du reste du projet.

## Changelog v1.5.0 (pour la release)

- `hideAbove` in game: new `/aepattern hideabove [<value> | off]` command and second **Hide above** slider on the config screen; `hideAbove` is now synced to clients (config screen on remote servers shows it).
- New `/aepattern scan [radius]` command listing pattern containers around you with pattern counts and flags (`[exceeds limit]`, `[hidden by hideAbove]`).
- Lowering the limit now warns when visible containers within 32 blocks hold more patterns than the new limit.
- Sync payload extended to limit + hideAbove (channel version 2, optional); 10 new strings in 22 languages; gallery screenshots.
- ✅ Tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with Jade 15.10.6.

## Changelog v1.4.1 (pour la release)

- Fixed Jade integration config translation in all 22 languages (fixes a dev-environment assertion on the title screen with Jade installed; proper label in Jade's plugin config screen).
- Tested in multiplayer on a local dedicated server (NeoForge 21.1.268 + AE2 19.2.20) with Jade 15.10.6: admin commands, server→client limit sync, item tooltip, Jade overlay and high-limit confirmation work.

## Changelog v1.4.0

- High limits above 16384 (up to 32704) now require a two-step confirmation: `/aepattern limit <value>` stores a pending request (warning + 60 s expiry) and `/aepattern limit confirm` (alias `/aepattern confirm`) applies it; pending requests shown by `/aepattern status`.
- Decode cap raised to 32704; config screen shows a read-only "Confirmed high limit" message above 16384; 3 new strings translated into 22 languages.
- ⚠️ Testing status: versions 1.3.0 and 1.4.0 have not been tested in multiplayer (singleplayer works; dedicated-server parts verified only).

## Changelog v1.3.0

- New admin tools: `/aepattern limit reset`, `/aepattern limit auto`, `/aepattern status`, `/aepattern reload`; clearer diagnostics on overflow (readable player message + server log with container name, position, count and limit) instead of a cryptic netty disconnect.
- Server → client limit sync (config screen read-only on remote servers, tooltips updated live).
- Optional `hideAbove` config option to hide containers with more than N patterns from the Pattern Access Terminal.
- Limit tooltip on the ME Pattern Access Terminal item; optional Jade tooltip on pattern containers (`Patterns: X (limit: Y)`).
- Icon in the NeoForge Mods list, non-fatal mixin injectors, Gradle build + GitHub Actions, new translations for all new strings in the 22 supported languages.

## Changelog v1.2.0

Added translations for 20 additional languages (22 in total): config screen, slider, reset button and `/aepattern limit` feedback are now available in English, 简体中文, हिन्दी, Español, Français, العربية, Português (Brasil), Русский, Bahasa Indonesia, Deutsch, 日本語, Türkçe, தமிழ், 繁體中文 (香港), Tiếng Việt, Filipino, 한국어, فارسی, Italiano, ไทย, ಕನ್ನಡ and Polski. No code changes.

## Changelog v1.1.0

First public release: configurable Pattern Access Terminal limit (128–16384, default 2048) via config/slider, admin command `/aepattern limit [<value>]` (permission level 2), bounded decoding (16384). Tested with NeoForge 21.1.268, AE2 19.2.20 and InsaneAE 1.1.2.
