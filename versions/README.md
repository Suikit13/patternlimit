# Pattern Access Limit — NeoForge ports (Minecraft versions affected by the 128-entry cap)

AE2 builds for these Minecraft versions contain the hard-coded `ByteBufCodecs.map(..., 128)` in
`PatternAccessTerminalPacket` (the same bug fixed by the root 1.21.1 build):

| Minecraft | NeoForge (tested) | AE2 (NeoForge) | Jade (compile, optional) | Build tool | Status |
|---|---|---|---|---|---|
| 1.20.5 | 20.5.10-beta (compatible 20.5.0-beta – 20.5.13-beta) | 18.0.1-alpha | 14.2.2+neoforge | NeoGradle 7.1.39 | beta — server + client tested |
| 1.20.6 | 20.6.144 | 18.1.3-alpha | 14.2.3+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |
| 1.21 | 21.0.167 | 19.0.19-beta | 15.1.6+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |
| 1.21.1 | 21.1.268 | 19.2.20 | 15.10.6+neoforge | ModDevGradle (root project) | release — fully tested (incl. live >128 transfer, AE2WTLib) |
| 26.1.2 | 26.1.2.130 | 26.1.16-beta | 26.1.12+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |
| 26.2 | 26.2.0.95 | 26.2.1-alpha | 26.2.10+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |
| 26.3 | 26.3.0.119 | 26.3.3-alpha | 26.3.5+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |
| 26.4.1 | 26.4.1.7-beta | 26.4.1-alpha | 26.4.3+neoforge | ModDevGradle 2.0.152 | beta — server + client tested |

AE2 for Minecraft 1.20.1–1.20.4 (AE2 15.x–17.x) does not have the 128 cap (raw `FriendlyByteBuf`
VarInt count), so these versions are not ported. Forge 1.21.1 has no AE2 build (AE2 19.x for 1.21.1
is NeoForge only).

## 1.20.5 specifics

- NeoForge 20.5.x publishes no ModDevGradle metadata, so the 1.20.5 port uses **NeoGradle 7.1.39**
  (`net.neoforged.gradle.userdev`). Dev runs use `runs/server` and `runs/client` instead of `run`.
- AE2 18.0.1-alpha still references `TickEvent.ServerTickEvent`, which NeoForge removed in
  **20.5.14-beta**. AE2 18.0.1-alpha crashes on 20.5.14+; the port therefore declares
  `neoforge` `[20.5.0-beta,20.5.14-beta)` and was tested with **NeoForge 20.5.10-beta**.
- AE2 18.1.3-alpha's own Jade plugin fails on Jade 14.2.3+neoforge (it calls the newer Jade 15
  `registerBlockComponent` API) — AE2's bug, unrelated to this mod. This mod's own Jade plugin loads
  fine on 1.20.5/1.20.6 with Jade 14.2.x.

## Building a port

From the repository root:

```powershell
# 1.20.5/1.20.6/1.21 require JDK 21, 26.x requires JDK 25 (Gradle toolchain)
.\gradlew.bat -p versions\1.20.5 build
.\gradlew.bat -p versions\1.20.6 build
.\gradlew.bat -p versions\1.21 build
.\gradlew.bat -p versions\26.1.2 build
.\gradlew.bat -p versions\26.2 build
.\gradlew.bat -p versions\26.3 build
.\gradlew.bat -p versions\26.4.1 build
```

The jar is written to `versions/<mc>/build/libs/patternlimit-1.5.1-mc<mc>.jar`
(the root project builds `build/libs/patternlimit-1.5.1.jar`).

For the 26.x ports, install JDK 25 (e.g. Temurin 25) and make sure Gradle can detect it
(`org.gradle.java.installations.paths=...` in `~/.gradle/gradle.properties`, or CI's
`org.gradle.java.installations.fromEnv=JAVA_HOME_21_X64,JAVA_HOME_25_X64`). In CI, both JDK 21 and
JDK 25 are installed by `actions/setup-java` and every project in the matrix is built with
`./gradlew -p <project> build`.

## Shared sources

Code and resources that are identical across every Minecraft version live once in shared/:

- shared/src/main/java: DynamicSlotsCodec, PatternLimitScanner, PatternLimitState, ClientLimitState,
  PatternLimitJadePlugin, PatternAccessTermMenuMixin, PatternAccessTerminalPacketMixin.
- shared/src/main/resources: patternlimit.mixins.json and all 22 language files (assets/patternlimit/lang/*.json).

Every build.gradle (root and ports) adds these two directories to sourceSets.main. Edit those files in shared/
only; version-specific files stay under each project's own src/. Version bootstrap files (neoforge.mods.toml)
and files that differ per API (commands, config, network payload, config screen, client setup) remain per project.

## Version-specific source differences

Most code is identical to the root project; only these API changes were adapted:

- **1.20.5**: same source as 1.20.6 (only `neoforge.mods.toml` dependency ranges and build files differ).
- **1.20.6**: `new ResourceLocation(namespace, path)` instead of `ResourceLocation.fromNamespaceAndPath(...)`.
- **26.1.2**: `ResourceLocation` → `Identifier`, `GuiGraphics` → `GuiGraphicsExtractor` (`extractRenderState`),
  `FMLEnvironment.getDist()`, `PermissionSet`/`Permissions.COMMANDS_GAMEMASTER`, `NameAndId`, `player.level()`,
  `ResourceKey.identifier()`.
- **26.2 / 26.3**: `Minecraft.setScreenAndShow(...)`; 26.3+ uses `ModConfig.Type.LOCAL` instead of `COMMON`.
- **26.4.1**: `Screen.extractRenderState(GuiGraphicsExtractor)` without mouse/partialTick args, `IntegerArgument`
  instead of Brigadier `IntegerArgumentType` in the command, `SuggestionProviders.serverOnly(...)` for tab
  completion (the `SharedSuggestionProvider` overload is gone), `Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS)`
  for `.requires(...)`, and a local suggestion helper.
- **26.1.2–26.4.1**: text colors need an opaque alpha channel in 26.x (`0xFFFFFFFF`, `0xFFA0A0A0`, `0xFF9FE6FF`);
  without it `GuiGraphicsExtractor.text()` silently skips the text. The 26.x `neoforge.mods.toml` uses
  `iconFile="icon.png"` (the `logoFile` property is deprecated in 26.x). GuideME is added to the dev runtime
  dependencies (`maven.modrinth:guideme`) as required by AE2 26.x at runtime.

## Runtime testing (2026-12-28)

Every port was booted in a dev dedicated server and a dev client against the AE2/Jade versions listed above:

- **Server:** mod and AE2 load, both mixins are applied (`PatternAccessTermMenuMixin`, `PatternAccessTerminalPacketMixin`),
  `/aepattern status`, `limit <value>` (incl. rounding and lower-limit warning), `limit <value>` above 16384 → pending
  request, `limit confirm`, `hideabove <value>|off`, `scan`, `reload` all return the expected results.
- **Client:** client starts, mixins are applied, the config screen opens and renders both sliders, labels and hint,
  and `PatternLimitJadePlugin` loads (where AE2's own Jade plugin also loads).
- The live transfer of a container with more than 128 patterns to a real Pattern Access Terminal was validated on
  **1.21.1 only** (190 patterns with AE2WTLib + Jade); the ports use the same `DynamicSlotsCodec` and mixin code.

## Re-test after the 1.5.1 refactor (2026-12-29)

Version 1.5.1 moves the sources shared by all projects into `shared/` and adds performance/packaging
improvements without changing behaviour. All 8 projects (root + 7 ports) build locally and in CI;
the 1.21 port passed the dedicated-server command test (`status`, `limit`, `hideabove`, `scan`,
high-limit confirmation).
