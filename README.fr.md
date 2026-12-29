# Pattern Access Limit

[![Modrinth](https://img.shields.io/badge/Modrinth-Pattern%20Access%20Limit-00AF5C)](https://modrinth.com/mod/patternlimit) [![CurseForge](https://img.shields.io/badge/CurseForge-Pattern%20Access%20Limit-F16436)](https://www.curseforge.com/minecraft/mc-mods/pattern-access-limit)

<img src="icon.png" width="140" alt="Icône de Pattern Access Limit">

**Relève la limite du Pattern Access Terminal d'Applied Energistics 2, fixée à 128 dans le code d'AE2, à une valeur configurable (128–16384, 2048 par défaut).**

Petit mod utilitaire NeoForge 1.21.1 pour les réseaux AE2 contenant un conteneur de patterns avec plus de 128 patterns — par exemple le **Quantum CPU** (1620 slots) ou l'**Insane Pattern Provider** d'InsaneAE, ou tout autre addon exposant un grand inventaire de patterns au ME Pattern Access Terminal.

> **Autres versions de Minecraft :** le jar principal cible **NeoForge 1.21.1**. Des jars séparés pour **1.20.5, 1.20.6, 1.21, 26.1.2, 26.2, 26.3 et 26.4.1** (les autres versions dont les builds AE2 ont le même plafond de 128 entrées) se trouvent dans [`versions/`](versions/README.md) — voir [Versions prises en charge](#versions-prises-en-charge).

---

## Le problème

AE2 19.2.x plafonne le paquet de mise à jour du Pattern Access Terminal à **128 entrées** :

```java
// appeng/core/network/clientbound/PatternAccessTerminalPacket.java
private static final StreamCodec<...> SLOTS_STREAM_CODEC = ByteBufCodecs
        .map(Int2ObjectOpenHashMap::new, ByteBufCodecs.SHORT.map(Short::intValue, Integer::shortValue),
                ItemStack.OPTIONAL_STREAM_CODEC, 128);
```

À l'ouverture du **ME Pattern Access Terminal**, le serveur envoie tous les slots de patterns non vides de chaque conteneur visible dans un seul paquet. Si un conteneur contient plus de 128 patterns, l'encodage échoue et tu es déconnecté :

```
Failed to encode packet 'clientbound/minecraft:custom_payload'
Caused by: java.lang.RuntimeException: Failed encoding custom payload ae2:pattern_access_terminal:
io.netty.handler.codec.EncoderException: 184 elements exceeded max size of: 128
    at appeng.core.network.clientbound.PatternAccessTerminalPacket.write(PatternAccessTerminalPacket.java:75)
```

Il n'existe pas d'option de configuration AE2 pour cette limite, et elle est toujours codée en dur à `128` en amont (vérifié sur la branche `main` d'AE2, décembre 2026). L'erreur n'arrive **pas** au chargement du monde et ton monde n'est pas corrompu : elle ne se produit qu'à l'ouverture du menu Pattern Access Terminal.

## Ce que fait le mod

- Redirige la construction de `SLOTS_STREAM_CODEC` dans `PatternAccessTerminalPacket` vers un codec dynamique (`DynamicSlotsCodec`). Le format réseau est inchangé ; seul le nombre maximum d'entrées est configurable.
- La limite est lue **au moment de l'encodage** : la modifier s'applique immédiatement, sans redémarrer le jeu.
- Valeur par défaut : **2048**. Plage normale : **128–16384** (slider et `/aepattern limit <valeur>`), arrondie au multiple de 64. Les valeurs au-dessus de 16384 jusqu'au maximum absolu **32704** sont réservées aux opérateurs du serveur et ne s'appliquent qu'après la confirmation en deux étapes `/aepattern limit <valeur>` puis `/aepattern limit confirm` dans les 60 secondes.
- Si un conteneur dépasse encore la limite configurée, la mise à jour du terminal est bloquée proprement : le joueur reçoit un message lisible (nom du conteneur, nombre, limite) et le log serveur enregistre le conteneur et sa position (aussi visible via `/aepattern status`).

## Fonctionnalités

- Écran de configuration en jeu avec **deux sliders** (Mods → Pattern Access Limit → Config) : la limite (128–16384) et **`hideAbove`** (0–32704, 0 = désactivé) — solo et hôte d'un serveur intégré. Sur un serveur distant, l'écran affiche la limite et le `hideAbove` du serveur (lecture seule, synchronisés automatiquement).
- Fichier de config : `config/patternlimit-common.toml` (`maxPatterns`, `hideAbove`).
- Commandes admin : **`/aepattern limit [<valeur> | reset | auto | confirm]`**, **`/aepattern hideabove [<valeur> | off]`**, **`/aepattern scan [rayon]`**, **`/aepattern confirm`**, **`/aepattern status`**, **`/aepattern reload`**.
- **Limite haute confirmée :** les valeurs au-dessus de 16384 (jusqu'à 32704) ne s'appliquent jamais directement — `/aepattern limit <valeur>` enregistre une demande en attente et une seconde commande `/aepattern limit confirm` (ou `/aepattern confirm`) dans les 60 s est obligatoire pour l'appliquer, avec un avertissement clair sur les paquets énormes et la mémoire client.
- **`hideAbove` en jeu :** `/aepattern hideabove <valeur>` masque du terminal les conteneurs contenant plus de N patterns (sauvegardé immédiatement et synchronisé aux clients) ; `/aepattern hideabove off` le désactive. Utile aux serveurs qui préfèrent masquer les très gros conteneurs plutôt que relever la limite.
- **Scan des conteneurs et avertissement à la baisse :** `/aepattern scan [rayon]` liste les conteneurs de patterns autour de toi (rayon par défaut 32, max 128) avec leur nombre de patterns, en signalant ceux qui dépassent la limite ou sont masqués par `hideAbove`. Quand tu abaisses la limite sous des conteneurs proches, `/aepattern limit` t'avertit immédiatement (plus gros conteneur, nombre) pour éviter de le découvrir en étant déconnecté.
- Diagnostic clair : un conteneur trop grand ne produit plus d'erreur netty cryptique — le joueur voit un message lisible et le serveur logge le nom du conteneur, sa position, le nombre de patterns et la limite actuelle.
- Ligne de tooltip sur l'item **ME Pattern Access Terminal** d'AE2 indiquant la limite actuelle, et tooltip **Jade** optionnel sur les conteneurs (`Patterns : X (limite : Y)`).
- Icône du projet affichée dans la liste des mods de NeoForge.
- Traduit en **22 langues** (voir [Langues](#langues)).
- Aucun bloc, item, recette ou donnée de monde ajouté ; le mod peut être ajouté ou retiré à tout moment sans risque pour tes sauvegardes.
- Compatible avec tous les addons AE2 — la limite s'applique au Pattern Access Terminal, pas à un addon précis.

## Versions prises en charge

Choisis le jar correspondant à ta version de Minecraft (le jar principal est la version 1.21.1) :

| Minecraft | NeoForge | AE2 (NeoForge) | Jar | Statut |
|---|---|---|---|---|
| 1.20.5 | 20.5.0-beta – 20.5.13-beta (testé 20.5.10-beta) | 18.0.1-alpha | `patternlimit-1.5.1-mc1.20.5.jar` | beta — serveur + client testés |
| 1.20.6 | 20.6.144+ | 18.1.3-alpha | `patternlimit-1.5.1-mc1.20.6.jar` | beta — serveur + client testés |
| 1.21 | 21.0.167+ | 19.0.19-beta | `patternlimit-1.5.1-mc1.21.jar` | beta — serveur + client testés |
| 1.21.1 | 21.1.169+ (testé 21.1.268) | 19.2.0+ (testé 19.2.20) | `patternlimit-1.5.1.jar` | release — entièrement testé (dont transfert réel >128, AE2WTLib, Jade) |
| 26.1.2 | 26.1.2.130+ | 26.1.16-beta | `patternlimit-1.5.1-mc26.1.2.jar` | beta — serveur + client testés |
| 26.2 | 26.2.0.95+ | 26.2.1-alpha | `patternlimit-1.5.1-mc26.2.jar` | beta — serveur + client testés |
| 26.3 | 26.3.0.119+ | 26.3.3-alpha | `patternlimit-1.5.1-mc26.3.jar` | beta — serveur + client testés |
| 26.4.1 | 26.4.1.3-beta+ (testé 26.4.1.7-beta) | 26.4.1-alpha | `patternlimit-1.5.1-mc26.4.1.jar` | beta — serveur + client testés |

- **Minecraft 1.20.1–1.20.4** (AE2 15.x–17.x sur Forge/NeoForge) ne sont **pas concernées** par le plafond de 128 entrées (ces versions d'AE2 utilisent un compteur VarInt sans plafond), aucun portage n'est donc nécessaire. Forge 1.21.1 n'a pas de build AE2 ; AE2 19.x pour 1.21.1 est uniquement NeoForge.
- **Particularité 1.20.5 :** AE2 18.0.1-alpha référence encore `TickEvent.ServerTickEvent`, supprimé dans NeoForge 20.5.14-beta ; utilise un build NeoForge 20.5.0-beta à 20.5.13-beta (testé sur 20.5.10-beta). Ce portage est compilé avec NeoGradle 7.1.39 car la branche 20.5 n'a pas de métadonnées ModDevGradle ; tous les autres portages et le projet racine utilisent ModDevGradle.
- **État des tests des portages :** chaque portage a été lancé le 2026-12-28 sur un serveur dédié de dev (mod + AE2 chargés, deux mixins appliqués, commandes `/aepattern status|limit|hideabove|scan|reload` et confirmation de limite haute testées) et un client de dev (écran de config affiché, plugin Jade chargé) avec le build AE2 indiqué ci-dessus. Le transfert réel de plus de 128 patterns n'a été validé que sur 1.21.1 (190 patterns avec AE2WTLib) ; les portages partagent le même code mixin/codec et restent marqués **beta** tant que leurs builds AE2 sont alpha/beta.
- Les portages se compilent depuis [`versions/<mc>`](versions/README.md) ; voir [Compilation](#compilation).

## Galerie

| | |
|---|---|
| <img src="docs/gallery/config-slider.png" width="420" alt="Écran de config avec les sliders limite et hideAbove"><br>**Config en jeu** — sliders limite et `hideAbove`. | <img src="docs/gallery/config-server.png" width="420" alt="Écran de config géré par le serveur"><br>**Géré par le serveur** — limite et `hideAbove` synchronisés depuis le serveur (lecture seule). |
| <img src="docs/gallery/jade.png" width="420" alt="Tooltip Jade sur un ME Pattern Provider"><br>**Tooltip Jade** — nombre de patterns et limite actuelle sur les conteneurs. | <img src="docs/gallery/tooltip.png" width="420" alt="Tooltip de l'item ME Pattern Access Terminal"><br>**Tooltip d'item** — limite actuelle sur l'item ME Pattern Access Terminal. |
| <img src="docs/gallery/commands-scan.png" width="420" alt="Commandes admin : status, scan et hideabove"><br>**Commandes admin** — `status`, `scan` et `hideabove`. | <img src="docs/gallery/commands-pending.png" width="420" alt="Limite haute en attente dans le chat"><br>**Confirmation de limite haute** — `/aepattern limit 25000` attend `/aepattern limit confirm`. |
| <img src="docs/gallery/commands-confirmed.png" width="420" alt="Limite haute confirmée dans le chat"><br>**Limite haute confirmée** — la nouvelle limite est appliquée et synchronisée aux clients. | |

## Prérequis (jar 1.21.1)

| Composant | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.169 ou plus récent (testé sur 21.1.268) |
| Applied Energistics 2 | 19.2.0 ou plus récent (testé sur 19.2.20) |

**Le mod est requis côté serveur ET côté clients** dès qu'un conteneur dépasse 128 patterns. Un client sans le mod utilise encore le décodeur d'origine d'AE2 (limite 128) et sera déconnecté du terminal (`DecoderException`) sur un réseau qui envoie plus de 128 patterns. Un client avec le mod accepte jusqu'à 32704 entrées, quelle que soit sa propre valeur configurée.

## Installation

1. Télécharge `patternlimit-<version>.jar` sur la page [Releases](../../releases).
2. Place-le dans le dossier `mods` de ton profil de jeu et/ou du serveur.
3. Redémarre le jeu/serveur.

Ajouter ou retirer le mod ne nécessite aucune migration de monde.

## Configuration

### Sliders en jeu (solo / serveur intégré)

Écran titre → **Mods** → **Pattern Access Limit** → **Config**. Deux sliders : **Limite** (128–16384) et **Masquer au-delà de** (0–32704, 0 = désactivé). Les valeurs sont sauvegardées à la fermeture de l'écran et s'appliquent immédiatement ; le bouton **Valeur par défaut (2048)** remet la limite à 2048 (`hideAbove` est conservé).

Sur un **serveur dédié**, l'écran de config affiche la limite et le `hideAbove` envoyés par le serveur (lecture seule) ; la config du serveur et les commandes `/aepattern` font foi. Le fichier local ne sert qu'en solo et en hôte LAN.

### Fichier de configuration

`config/patternlimit-common.toml` (dossier du jeu en solo/hôte LAN, dossier du serveur pour un serveur dédié) :

```toml
maxPatterns = 2048
# 0 = désactivé. Les conteneurs de plus de N patterns sont masqués du Pattern Access Terminal.
hideAbove = 0
```

- `maxPatterns` : nombre maximum de patterns non vides par conteneur que le Pattern Access Terminal peut synchroniser. Plage normale 128–16384 (2048 par défaut, slider). Les valeurs au-dessus de 16384 jusqu'à 32704 sont des limites hautes : en jeu, elles ne sont acceptées que par la confirmation admin en deux étapes (`/aepattern limit <valeur>` puis `/aepattern limit confirm`). Modifier directement le fichier serveur reste bien sûr possible pour le propriétaire du serveur.
- `hideAbove` : optionnel. Si > 0, tout conteneur contenant plus de N patterns est masqué du Pattern Access Terminal (ses patterns fonctionnent normalement ; plage 0–32704). Utile aux serveurs qui préfèrent masquer les très gros conteneurs plutôt que relever la limite.

Les deux options sont rechargées automatiquement quand le fichier change sur le disque ; `/aepattern reload` les relit et resynchronise les clients connectés.

### Commandes admin

```
/aepattern limit              → affiche la limite actuelle du serveur
/aepattern limit <valeur>     → règle la limite (128–16384) et l'enregistre dans la config du serveur
                                (au-dessus de 16384 jusqu'à 32704 : enregistre seulement une demande en attente)
/aepattern confirm            → applique une limite haute en attente (> 16384) dans les 60 secondes
/aepattern limit confirm      → alias : applique la limite haute en attente dans les 60 secondes
/aepattern limit reset        → remet la limite par défaut (2048) et efface toute demande en attente
/aepattern limit auto         → utilise le maximum normal (16384) et efface toute demande en attente
/aepattern hideabove          → affiche la valeur actuelle de hideAbove
/aepattern hideabove <valeur> → masque les conteneurs de plus de <valeur> patterns (0–32704), sauvegarde et synchronise
/aepattern hideabove off      → désactive le masquage (équivalent à 0)
/aepattern scan [rayon]       → liste les conteneurs de patterns autour de toi (32 par défaut, max 128 blocs)
/aepattern status             → limite, réglage hideAbove, dernier conteneur bloqué et demande haute en attente
/aepattern reload             → relit le fichier de config et resynchronise les clients connectés
```

- Une valeur qui n'est pas un multiple de 64 est arrondie au multiple le plus proche, avec un message indiquant la valeur demandée.
- Les valeurs hors plage sont rejetées (`Integer must not be less than 128` / `must not be more than 32704`).
- **Limites hautes (> 16384, jusqu'à 32704) :** `/aepattern limit 20000` **n'applique pas** la valeur immédiatement. La commande affiche un avertissement (paquets énormes, mémoire/bande passante client) et enregistre une demande en attente pendant 60 secondes ; seule `/aepattern limit confirm` (ou `/aepattern confirm`) dans ce délai l'applique. La demande est effacée par tout changement/réinitialisation/reload ou à l'expiration. `/aepattern status` affiche la demande en attente et signale une limite haute confirmée.
- La complétion tab propose les valeurs courantes (128, 256, 512, 1024, 2048, 4096, 8192, 16384, 20480, 24576, 28672, 32704).
- **Commande `hideAbove` :** `/aepattern hideabove <valeur>` règle le seuil (0–32704, valeur exacte, sans arrondi), l'enregistre dans `config/patternlimit-common.toml` et le pousse aux clients connectés ; `/aepattern hideabove off` le désactive. `hideAbove` et la limite sont indépendants.
- **`/aepattern scan [rayon]` :** parcourt les chunks chargés autour de la source (rayon par défaut 32 blocs, max 128, distance 3D) et liste les conteneurs de patterns (`PatternContainer`) triés par nombre de patterns, avec coordonnées et marqueurs `[exceeds limit]` / `[hidden by hideAbove]`. Lecture seule ; affiche jusqu'à 10 conteneurs contenant des patterns.
- **Avertissement à la baisse :** quand `/aepattern limit <valeur>` (y compris `reset`, `auto`, `confirm`) est lancée par un joueur, le même scan de 32 blocs est effectué : si des conteneurs visibles contiennent désormais plus de patterns que la nouvelle limite, un avertissement rouge indique combien et lequel est le plus gros — ouvrir le terminal dessus déconnecterait les joueurs.
- La nouvelle valeur s'applique immédiatement à la prochaine mise à jour du Pattern Access Terminal et est poussée à tous les clients moddés connectés (écran de config / tooltips mis à jour).
- **Permissions :** niveau de permission 2 (opérateurs, ex. `/op`, et console du serveur). Le propriétaire d'un monde solo peut aussi l'utiliser même sans tricher. Les joueurs normaux ne voient pas la commande et ne peuvent pas changer la limite.

## Fonctionnement

`PatternAccessTerminalPacket` construit le codec de sa table de slots dans son initialiseur statique avec `ByteBufCodecs.map(..., 128)`. Le mod utilise un Mixin `@Redirect` sur cet appel `ByteBufCodecs.map(...)` et renvoie `DynamicSlotsCodec` à la place :

- `encode` : vérifie `slots.size()` par rapport à la limite configurée en direct, puis délègue au codec standard avec le même codec de clés (`SHORT` → index de slot) et de valeurs (`ItemStack.OPTIONAL_STREAM_CODEC`).
- `decode` : délègue au codec standard avec un maximum dur de 32704 (le plus grand multiple de 64 tenant dans un index de slot SHORT) — le compteur vient du réseau et n'est jamais utilisé sans borne pour allouer de la mémoire. Les limites normales restent ≤ 16384 ; les valeurs supérieures ne sont réglées qu'après la confirmation en deux étapes côté serveur.

Le format du paquet est identique à celui d'AE2 ; seul le nombre maximum d'entrées change. Aucun paquet client → serveur, menu, contrôle de slot ou logique d'inventaire n'est modifié.

Un second mixin cible le `PatternAccessTermMenu` d'AE2 :

- `sendFullUpdate` : avant qu'AE2 ne construise le paquet de mise à jour complète, les conteneurs visibles sont vérifiés par rapport à la limite. Si l'un est trop grand, le joueur est déconnecté avec un message clair et traduit (nom, nombre de patterns, limite) et le log serveur enregistre le conteneur, sa position et la limite. Cela remplace la déconnexion cryptique `EncoderException` de netty.
- `isVisible` : implémente le filtre optionnel `hideAbove`.

La config mixin utilise des injecteurs non fatals (`defaultRequire: 0`) : si une future mise à jour d'AE2 renomme ou supprime ces internes, le mod logge des avertissements et reste chargé au lieu de faire planter le jeu — une mise à jour du mod rétablira le correctif.

Un petit payload optionnel serveur → client (`patternlimit:sync_limit`, canal version 2) envoie aux clients moddés la limite et le `hideAbove` du serveur pour l'affichage uniquement. Enregistré comme canal optionnel : les clients sans le mod (ou avec une autre version du payload) ne reçoivent simplement pas la synchro.

## Notes sécurité / administration serveur

- Le paquet modifié est **clientbound uniquement** (serveur → client). Le mod n'ajoute aucun paquet client → serveur et ne touche pas à la logique de déplacement des patterns d'AE2 (`doAction`, `quickMovePattern`), qui reste autoritaire et validée côté serveur. Relever le plafond d'entrées ne crée pas de faille de duplication.
- La limite est contrôlée par la config/commande du serveur ; les clients ne peuvent pas élever la limite du serveur.
- Les commandes exigent la permission niveau 2 et les valeurs sont bornées (limite 128–32704, hideAbove 0–32704) ; `/aepattern scan` ne fait que lire les block entities chargées autour de la source.
- Le nombre d'entrées décodées est borné à 32704 (empêche un serveur malveillant de forcer une allocation illimitée côté client).
- Valeurs conseillées pour un serveur : **2048–4096**. Les valeurs très élevées (ex. 16384) synchronisent une très grande liste à chaque joueur qui ouvre le terminal, avec des paquets volumineux et une consommation mémoire/bande passante accrue.
- Si un admin baisse la limite sous le nombre de patterns d'un conteneur, ouvrir le terminal sur ce réseau déconnecte le joueur avec le message clair décrit plus haut (et logge les détails pour les admins). Sinon, `hideAbove` permet de masquer les très gros conteneurs du terminal tout en les gardant fonctionnels.
- Le payload optionnel de synchronisation est uniquement serveur → client ; il transporte deux entiers (limite et hideAbove) et ne peut rien modifier côté serveur. Le canal est versionné (v2) : les versions de client différentes ignorent simplement la synchro.

## Dépannage

- **« … exceeded max size of: 128 » / `Failed to encode packet 'clientbound/minecraft:custom_payload'`** : le mod n'est pas chargé sur le serveur (ou la limite configurée vaut 128 / est trop basse). Installe le mod sur le serveur et vérifie `/aepattern status`. Les clients qui ouvrent le terminal avec plus de 128 patterns doivent aussi avoir le mod.
- **« Pattern container 'X' has N patterns, exceeding the server limit of M »** : la limite du serveur est sous le nombre de patterns de ce conteneur. Augmente-la avec `/aepattern limit <valeur>` (ou `/aepattern limit auto`), ou masque le conteneur avec `/aepattern hideabove <valeur>`.
- **Les joueurs sont déconnectés à l'ouverture du terminal après une mise à jour d'AE2** : cherche `patternlimit` dans `latest.log` (avertissements mixin) — les injecteurs non fatals gardent le jeu lancé mais le correctif peut nécessiter une mise à jour du mod pour la nouvelle version d'AE2.
- **L'écran de config est en lecture seule sur un serveur** : c'est normal — il affiche la limite du serveur ; seuls la config serveur / les commandes admin peuvent la changer.

## Langues

Tous les textes du mod (écran de configuration avec sliders limite et `hideAbove`, bouton de réinitialisation et retours de `/aepattern limit` / `hideabove` / `scan`) sont traduits en 22 langues — les langues les plus parlées parmi celles prises en charge par Minecraft Java :

| # | Langue | Locale |
|---|---|---|
| 1 | English (anglais) | `en_us` |
| 2 | 简体中文 (mandarin) | `zh_cn` |
| 3 | हिन्दी (hindi) | `hi_in` |
| 4 | Español (espagnol) | `es_es` |
| 5 | Français | `fr_fr` |
| 6 | العربية (arabe) | `ar_sa` |
| 7 | Português – Brasil (portugais) | `pt_br` |
| 8 | Русский (russe) | `ru_ru` |
| 9 | Bahasa Indonesia (indonésien) | `id_id` |
| 10 | Deutsch (allemand) | `de_de` |
| 11 | 日本語 (japonais) | `ja_jp` |
| 12 | Türkçe (turc) | `tr_tr` |
| 13 | தமிழ் (tamoul) | `ta_in` |
| 14 | 繁體中文 – 香港 (cantonais / chinois traditionnel) | `zh_hk` |
| 15 | Tiếng Việt (vietnamien) | `vi_vn` |
| 16 | Filipino | `fil_ph` |
| 17 | 한국어 (coréen) | `ko_kr` |
| 18 | فارسی (persan) | `fa_ir` |
| 19 | Italiano (italien) | `it_it` |
| 20 | ไทย (thaï) | `th_th` |
| 21 | ಕನ್ನಡ (kannada) | `kn_in` |
| 22 | Polski (polonais) | `pl_pl` |

Le client Minecraft choisit automatiquement la traduction correspondant à la langue sélectionnée ; aucune configuration nécessaire. Certaines des langues les plus parlées au monde (bengali, ourdou, marathi, télougou, haoussa, swahili…) ne disposent pas de locale sélectionnable dans Minecraft Java 1.21.1 et ne sont donc pas incluses. Les traductions sont faites au mieux ; les corrections sont bienvenues via les issues ou pull requests.

## Compatibilité et limites

- ✅ **État des tests — la version 1.5.0 a été testée en multijoueur** sur un serveur dédié local (NeoForge 21.1.268 + AE2 19.2.20) avec un client sous Jade 15.10.6 : commandes (`limit`, `hideabove`, `scan`, `status`, confirmation des limites hautes, rejet des valeurs hors limites), synchronisation serveur → client (limite + `hideAbove`, tooltip de l'item, overlay Jade), écran de config (deux sliders en solo, valeurs du serveur en lecture seule) et confirmation en deux étapes fonctionnent. Le solo fonctionne aussi. Les versions 1.3.0 et 1.4.0 n'ont été vérifiées que sur serveur dédié (commandes, rechargement de config, application des mixins) et pas en multijoueur sur ces builds. Merci de signaler tout problème sur GitHub. Les sept portages NeoForge (1.20.5, 1.20.6, 1.21, 26.1.2–26.4.1) ont été testés en runtime en dev le 2026-12-28 : démarrage d'un serveur dédié avec les deux mixins appliqués, toutes les commandes `/aepattern` (dont confirmation et reload), et démarrage d'un client avec affichage de l'écran de config ; le transfert réel de plus de 128 patterns n'a pas été refait sur les portages (uniquement sur 1.21.1). La version 1.5.1 n'apporte que des améliorations de performance et de packaging (aucun changement de fonctionnalité) et a passé le test des commandes sur serveur dédié 1.21 ainsi que le build CI des 8 projets.
- Cible `PatternAccessTerminalPacket` et `PatternAccessTermMenu` d'AE2 19.2.x (vérifié avec AE2 19.2.20). Si une future version d'AE2 ou de Minecraft modifie ces classes, le mod devra être mis à jour (mixins non fatals : voir [Fonctionnement](#fonctionnement)).
- Vérifié avec InsaneAE 1.21.1-1.1.2 (Quantum CPU avec 190 patterns) sur NeoForge 21.1.268. Intégration Jade testée contre l'API Jade 15.10.x (ligne `Patterns : X (limite : Y)` sur les conteneurs).
- Ne pas installer avec un autre mod qui patche le même codec de `PatternAccessTerminalPacket`.
- Minecraft 1.20.1–1.20.4 (AE2 15.x–17.x) n'ont pas de plafond de 128 entrées et n'ont pas besoin de portage ; Forge 1.21.1 n'a pas de build AE2 (AE2 19.x pour 1.21.1 est uniquement NeoForge).
- Le slider en jeu ne modifie que la config locale ; sur un serveur dédié l'écran est en lecture seule et les commandes `/aepattern` / la config serveur font foi.

## Compilation

Prérequis : JDK 21 pour le projet racine et les portages 1.20.5–1.21 ; les portages 26.x nécessitent en plus un toolchain JDK 25 détecté par Gradle (wrapper Gradle inclus ; NeoForge ModDevGradle gère les dépendances Minecraft/AE2, NeoGradle est utilisé pour 1.20.5).

```bash
./gradlew build                        # jar racine 1.21.1 : build/libs/patternlimit-<version>.jar
./gradlew runServer                    # optionnel : serveur de test
./gradlew runClient                    # optionnel : client de test

# Portages (même wrapper, projets Gradle séparés dans versions/<mc>)
./gradlew -p versions/1.20.6 build     # -> versions/1.20.6/build/libs/patternlimit-<version>-mc1.20.6.jar
./gradlew -p versions/26.4.1 build     # -> versions/26.4.1/build/libs/patternlimit-<version>-mc26.4.1.jar
```

- `./gradlew build` résout automatiquement NeoForge 21.1.268, Minecraft 1.21.1 et Applied Energistics 2 19.2.20 (Maven Central).
- Pour les portages 26.x, installe JDK 25 et rends-le détectable par Gradle (`org.gradle.java.installations.paths=...` dans `~/.gradle/gradle.properties`, ou `org.gradle.java.installations.fromEnv`) ; voir [versions/README.md](versions/README.md).
- `build.ps1` reste une alternative légère Windows/PowerShell qui compile avec `javac` contre une installation locale de Modrinth App (adapte les chemins en haut du script).
- Les workflows GitHub Actions (`.github/workflows/build.yml` et `release.yml`) compilent le jar racine et tous les portages sur les push/PR, et les attachent aux releases GitHub quand un tag `v*` est poussé.

Arborescence :

```
shared/src/main/java/com/suikito/patternlimit/   (partagé par la racine + tous les portages)
  DynamicSlotsCodec.java            limite d'encodage dynamique + décodage borné
  PatternLimitScanner.java          scan des conteneurs de patterns autour d'une position
  PatternLimitState.java            logger + dernier conteneur bloqué (diagnostic)
  mixin/PatternAccessTerminalPacketMixin.java   @Redirect sur ByteBufCodecs.map(...)
  mixin/PatternAccessTermMenuMixin.java         pré-vérification full update + filtre hideAbove
  client/ClientLimitState.java      copie client de la limite et du hideAbove du serveur
  client/PatternLimitJadePlugin.java            plugin Jade optionnel (chargé seulement avec Jade)
shared/src/main/resources/
  patternlimit.mixins.json
  assets/patternlimit/lang/*.json   (22 langues)
src/main/java/com/suikito/patternlimit/         (racine 1.21.1 ; copies par version dans versions/<mc>/)
  PatternLimitMod.java              point d'entrée (config, réseau, commande, setup client)
  PatternLimitConfig.java           ModConfigSpec (maxPatterns, hideAbove), bornes, save/reload
  PatternLimitCommand.java          /aepattern limit|hideabove|scan|status|reload
  PatternLimitNetwork.java          sync serveur -> client (limite + hideAbove, payload optionnel)
  SyncLimitPayload.java             payload de sync + codec
  PatternLimitUtil.java             comptage des patterns, filtre hideAbove, description des conteneurs
  client/ClientSetup.java           enregistre l'écran de config et le tooltip d'item
  client/PatternLimitConfigScreen.java          écran sliders limite + hideAbove / géré par le serveur
  client/PatternLimitTooltip.java               ligne de tooltip sur l'item ME Pattern Access Terminal
  client/PatternContainerProvider.java          composant Jade ("Patterns : X (limite : Y)")
src/main/resources/
  META-INF/neoforge.mods.toml
```

## Changelog

### 1.5.1

- **Performance (aucun changement de comportement) :** la pré-vérification du full update du terminal et le filtre `hideAbove` sautent le scan des conteneurs dont la taille d'inventaire ne peut pas dépasser le seuil ; `hideAbove` est mis en cache ; `/aepattern scan` ne copie plus la map de block entities des chunks ; les sliders de l'écran de config regroupent les synchros serveur pendant le glissement (envoi immédiat à la fermeture).
- Icône recompressée sans perte (171 Ko → 141 Ko ; jars ~215 Ko).
- Sources identiques aux 8 projets déplacées dans `shared/` (7 classes Java, config des mixins, 22 fichiers de langue) ; chaque projet Gradle les inclut.

### 1.5.0

- **`hideAbove` en jeu :** nouvelle commande `/aepattern hideabove [<valeur> | off]` (permission 2, sauvegardée et synchronisée aux clients), et second slider **Masquer au-delà de** (0–32704, 0 = désactivé) dans l'écran de config. Sur un serveur distant, l'écran affiche désormais aussi le `hideAbove` du serveur.
- **`/aepattern scan [rayon]` :** liste les conteneurs de patterns autour de la source (rayon par défaut 32, max 128 blocs) avec leur nombre de patterns et les marqueurs `[exceeds limit]` / `[hidden by hideAbove]`.
- **Avertissement à la baisse :** `/aepattern limit` (et `reset`/`auto`/`confirm`) prévient désormais quand des conteneurs visibles dans un rayon de 32 blocs contiennent plus de patterns que la nouvelle limite, en nommant le plus gros.
- Payload de synchronisation serveur → client étendu à `limit` + `hideAbove` (canal version 2, optionnel : les versions de client différentes ignorent simplement la synchro).
- 10 nouvelles chaînes traduites dans les 22 langues ; captures d'écran ajoutées au README et dans docs.
- **Portages NeoForge** pour Minecraft 1.20.5, 1.20.6, 1.21 et 26.1.2–26.4.1 dans [`versions/`](versions/README.md) (beta, mêmes fonctionnalités 1.5.0 adaptées à chaque API) : 1.20.5 utilise NeoGradle, les autres ModDevGradle ; jars nommés `patternlimit-1.5.1-mc<version>.jar`.

### 1.4.1

- Correction de la traduction de configuration de l'intégration Jade (`config.jade.plugin_patternlimit.container_patterns`) dans les 22 langues — corrige une assertion en environnement de dev sur l'écran titre avec Jade installé et affiche un libellé propre dans l'écran de config des plugins Jade.

### 1.4.0

- **Limites hautes au-dessus de 16384 soumises à confirmation :** `/aepattern limit <valeur>` accepte jusqu'à 32704, mais les valeurs au-dessus du maximum normal (16384) ne s'appliquent jamais directement — un avertissement s'affiche et l'opérateur doit confirmer avec `/aepattern limit confirm` (ou `/aepattern confirm`) dans les 60 secondes. Les demandes en attente sont effacées par tout changement/réinitialisation/reload ou à l'expiration ; `/aepattern status` les affiche.
- Plafond de décodage relevé à 32704 (maximum absolu, plus grand multiple de 64 tenant dans un index SHORT) ; les limites normales restent 128–16384.
- L'écran de config affiche un message en lecture seule « limite haute confirmée » quand la valeur locale dépasse 16384.
- 3 nouvelles chaînes traduites dans les 22 langues.
- ⚠️ **État des tests :** les versions 1.3.0 et 1.4.0 **ne sont pas entièrement testées** — seuls les commandes du serveur dédié, le rechargement de config et l'application des mixins ont été vérifiés ; les fonctionnalités côté client n'ont pas encore été vérifiées dans un vrai client.

### 1.3.0

- **Outils admin :** nouvelles commandes `/aepattern limit reset`, `/aepattern limit auto`, `/aepattern status`, `/aepattern reload` ; `/aepattern status` indique la limite, `hideAbove` et le dernier conteneur bloqué par la limite.
- **Diagnostic lisible au lieu d'une déconnexion cryptique :** la mise à jour complète du Pattern Access Terminal est pré-vérifiée ; en cas de dépassement, le joueur reçoit un message clair et traduit (nom du conteneur, nombre de patterns, limite) et le log serveur enregistre le conteneur, sa position et la limite.
- **Synchronisation serveur → client :** les clients moddés voient la limite du serveur dans l'écran de config (lecture seule) et les tooltips ; les changements de limite sont diffusés immédiatement.
- **Option `hideAbove` :** masque du Pattern Access Terminal les conteneurs de plus de N patterns (0 = désactivé).
- **Tooltips :** limite actuelle sur l'item ME Pattern Access Terminal d'AE2, et tooltip Jade optionnel sur les conteneurs (`Patterns : X (limite : Y)`).
- **Icône dans la liste des mods :** `logoFile` + métadonnées (auteurs, URLs) dans `neoforge.mods.toml`, icône intégrée au jar.
- **Résilience :** injecteurs mixin non fatals (`defaultRequire: 0`, `required: false`) ; avertissements dans le log au lieu d'un crash si les internes d'AE2 changent.
- **Distribution :** build Gradle (ModDevGradle 2.0.x, wrapper Gradle) + workflows GitHub Actions pour les builds et les releases taguées.
- **Docs :** section dépannage, templates d'issue GitHub, store listing mis à jour. Tous les nouveaux textes UI/commandes traduits dans les 22 langues.

### 1.2.0

- Ajout des traductions pour 22 langues (voir [Langues](#langues)) ; aucun changement de code.

### 1.1.0

- Première version publique.
- Commande admin `/aepattern limit [<valeur>]` (permission niveau 2 / console / propriétaire solo), effet immédiat et persistance.
- Décodage plafonné à 16384 (illimité avant) et message d'erreur plus clair.
- Traductions anglaises et françaises de la commande.

### 1.0.0

- Mixin relevant la limite du Pattern Access Terminal d'AE2 vers une valeur configurable (2048 par défaut, plage 128–16384).
- Fichier de config `config/patternlimit-common.toml`, écran slider en jeu, traductions `en_us` / `fr_fr`.

## Liens

- **Modrinth :** https://modrinth.com/mod/patternlimit
- **CurseForge :** https://www.curseforge.com/minecraft/mc-mods/pattern-access-limit
- **GitHub :** https://github.com/Suikit13/patternlimit

## Licence

- **Code et documentation :** [MIT](LICENSE) © 2026 Suikit.
- **Icône du projet (`icon.png`) :** dérivée des textures d'Applied Energistics 2 — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — sous licence [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). L'icône est distribuée sous cette même licence CC BY-NC-SA 3.0 (attribution, non commercial, partage à l'identique) et n'est pas couverte par la licence MIT du reste du projet.

Non affilié à Applied Energistics 2, NeoForge, InsaneAE ni à aucun autre addon.
