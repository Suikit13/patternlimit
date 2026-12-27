# Pattern Access Limit

<img src="icon.png" width="140" alt="Icône de Pattern Access Limit">

**Relève la limite du Pattern Access Terminal d'Applied Energistics 2, fixée à 128 dans le code d'AE2, à une valeur configurable (128–16384, 2048 par défaut).**

Petit mod utilitaire NeoForge 1.21.1 pour les réseaux AE2 contenant un conteneur de patterns avec plus de 128 patterns — par exemple le **Quantum CPU** (1620 slots) ou l'**Insane Pattern Provider** d'InsaneAE, ou tout autre addon exposant un grand inventaire de patterns au ME Pattern Access Terminal.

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
- Valeur par défaut : **2048**. Plage autorisée : **128–16384**, arrondie au multiple de 64 (comme le slider en jeu).
- Si un conteneur dépasse encore la limite configurée, la connexion est fermée avec un message clair donnant le nombre, la limite actuelle et comment l'augmenter.

## Fonctionnalités

- Écran de configuration en jeu avec un **slider** (Mods → Pattern Access Limit → Config) — utile en solo et sur l'hôte d'un serveur intégré.
- Fichier de config : `config/patternlimit-common.toml` (`maxPatterns`).
- Commande admin : **`/aepattern limit [<valeur>]`** pour les serveurs dédiés.
- Traduit en **22 langues** (voir [Langues](#langues)).
- Aucun bloc, item, recette ou donnée de monde ajouté ; le mod peut être ajouté ou retiré à tout moment sans risque pour tes sauvegardes.
- Compatible avec tous les addons AE2 — la limite s'applique au Pattern Access Terminal, pas à un addon précis.

## Prérequis

| Composant | Version |
|---|---|
| Minecraft | 1.21.1 |
| NeoForge | 21.1.169 ou plus récent (testé sur 21.1.268) |
| Applied Energistics 2 | 19.2.0 ou plus récent (testé sur 19.2.20) |

**Le mod est requis côté serveur ET côté clients** dès qu'un conteneur dépasse 128 patterns. Un client sans le mod utilise encore le décodeur d'origine d'AE2 (limite 128) et sera déconnecté du terminal (`DecoderException`) sur un réseau qui envoie plus de 128 patterns. Un client avec le mod accepte jusqu'à 16384 entrées, quelle que soit sa propre valeur configurée.

## Installation

1. Télécharge `patternlimit-<version>.jar` sur la page [Releases](../../releases).
2. Place-le dans le dossier `mods` de ton profil de jeu et/ou du serveur.
3. Redémarre le jeu/serveur.

Ajouter ou retirer le mod ne nécessite aucune migration de monde.

## Configuration

### Slider en jeu (solo / serveur intégré)

Écran titre → **Mods** → **Pattern Access Limit** → **Config**. Déplace le slider entre 128 et 16384 ; la valeur est sauvegardée à la fermeture de l'écran et s'applique immédiatement. Le bouton **Valeur par défaut (2048)** remet 2048.

Sur un **serveur dédié**, le slider ne modifie que ton fichier de config local ; le serveur utilise sa propre config et la commande ci-dessous.

### Fichier de configuration

`config/patternlimit-common.toml` (dossier du jeu en solo/hôte LAN, dossier du serveur pour un serveur dédié) :

```toml
maxPatterns = 2048
```

### Commande admin

```
/aepattern limit              → affiche la limite actuelle du serveur
/aepattern limit <valeur>     → règle la limite (128–16384) et l'enregistre dans la config du serveur
```

- Une valeur qui n'est pas un multiple de 64 est arrondie au multiple le plus proche, avec un message indiquant la valeur demandée.
- Les valeurs hors plage sont rejetées (`Integer must not be less than 128` / `must not be more than 16384`).
- La complétion tab propose les valeurs courantes (128, 256, 512, 1024, 2048, 4096, 8192, 16384).
- La nouvelle valeur s'applique immédiatement à la prochaine mise à jour du Pattern Access Terminal.
- **Permissions :** niveau de permission 2 (opérateurs, ex. `/op`, et console du serveur). Le propriétaire d'un monde solo peut aussi l'utiliser même sans tricher. Les joueurs normaux ne voient pas la commande et ne peuvent pas changer la limite.

## Fonctionnement

`PatternAccessTerminalPacket` construit le codec de sa table de slots dans son initialiseur statique avec `ByteBufCodecs.map(..., 128)`. Le mod utilise un Mixin `@Redirect` sur cet appel `ByteBufCodecs.map(...)` et renvoie `DynamicSlotsCodec` à la place :

- `encode` : vérifie `slots.size()` par rapport à la limite configurée en direct, puis délègue au codec standard avec le même codec de clés (`SHORT` → index de slot) et de valeurs (`ItemStack.OPTIONAL_STREAM_CODEC`).
- `decode` : délègue au codec standard avec un maximum dur de 16384 — le compteur vient du réseau et n'est jamais utilisé sans borne pour allouer de la mémoire.

Le format du paquet est identique à celui d'AE2 ; seul le nombre maximum d'entrées change. Aucun paquet client → serveur, menu, contrôle de slot ou logique d'inventaire n'est modifié.

## Notes sécurité / administration serveur

- Le paquet modifié est **clientbound uniquement** (serveur → client). Le mod n'ajoute aucun paquet client → serveur et ne touche pas à la logique de déplacement des patterns d'AE2 (`doAction`, `quickMovePattern`), qui reste autoritaire et validée côté serveur. Relever le plafond d'entrées ne crée pas de faille de duplication.
- La limite est contrôlée par la config/commande du serveur ; les clients ne peuvent pas élever la limite du serveur.
- La commande exige la permission niveau 2 et la valeur est bornée à 128–16384.
- Le nombre d'entrées décodées est borné à 16384 (empêche un serveur malveillant de forcer une allocation illimitée côté client).
- Valeurs conseillées pour un serveur : **2048–4096**. Les valeurs très élevées (ex. 16384) synchronisent une très grande liste à chaque joueur qui ouvre le terminal, avec des paquets volumineux et une consommation mémoire/bande passante accrue.
- Si un admin baisse la limite sous le nombre de patterns d'un conteneur, ouvrir le terminal sur ce réseau redéconnectera pour ce conteneur (avec le message explicite décrit plus haut).

## Langues

Tous les textes du mod (écran de configuration, slider, bouton de réinitialisation et retours de `/aepattern limit`) sont traduits en 22 langues — les langues les plus parlées parmi celles prises en charge par Minecraft Java :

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

- Cible le `PatternAccessTerminalPacket` d'AE2 19.2.x (vérifié avec AE2 19.2.20). Si une future version d'AE2 ou de Minecraft modifie cette classe, le mod devra être mis à jour.
- Vérifié avec InsaneAE 1.21.1-1.1.2 (Quantum CPU avec 190 patterns) sur NeoForge 21.1.268.
- Ne pas installer avec un autre mod qui patche le même codec de `PatternAccessTerminalPacket`.
- Le slider en jeu ne modifie que la config locale ; sur un serveur dédié, utiliser `/aepattern limit` ou la config du serveur.

## Compilation

Prérequis : JDK 21+ et les bibliothèques d'une installation NeoForge 1.21.1 + AE2 19.2.20.

`build.ps1` est un petit script Windows/PowerShell qui compile les sources avec `javac` contre les jars du dossier de bibliothèques de Modrinth App et produit `build/libs/patternlimit-<version>.jar`. Adapte le chemin `$javac` et les chemins `$libs` / `$profile` en haut du script à ta configuration.

Arborescence :

```
src/main/java/com/suikito/patternlimit/
  PatternLimitMod.java              point d'entrée (config, commande, setup client)
  PatternLimitConfig.java           ModConfigSpec, bornes, sauvegarde
  DynamicSlotsCodec.java            limite d'encodage dynamique + décodage borné
  PatternLimitCommand.java          /aepattern limit
  mixin/PatternAccessTerminalPacketMixin.java   @Redirect sur ByteBufCodecs.map(...)
  client/ClientSetup.java           enregistre l'écran de config
  client/PatternLimitConfigScreen.java          écran slider
src/main/resources/
  META-INF/neoforge.mods.toml
  patternlimit.mixins.json
  assets/patternlimit/lang/en_us.json
  assets/patternlimit/lang/fr_fr.json
```

## Changelog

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

## Licence

- **Code et documentation :** [MIT](LICENSE) © 2026 Suikit.
- **Icône du projet (`icon.png`) :** dérivée des textures d'Applied Energistics 2 — © 2020 Ridanisaurus Rid, © 2013–2020 AlgorithmX2 et al. — sous licence [CC BY-NC-SA 3.0](https://creativecommons.org/licenses/by-nc-sa/3.0/). L'icône est distribuée sous cette même licence CC BY-NC-SA 3.0 (attribution, non commercial, partage à l'identique) et n'est pas couverte par la licence MIT du reste du projet.

Non affilié à Applied Energistics 2, NeoForge, InsaneAE ni à aucun autre addon.
