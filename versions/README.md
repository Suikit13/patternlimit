# Pattern Access Limit — NeoForge ports (Minecraft versions affected by the 128-entry cap)

AE2 builds for these Minecraft versions contain the hard-coded `ByteBufCodecs.map(..., 128)` in
`PatternAccessTerminalPacket` (the same bug fixed by the root 1.21.1 build):

| Minecraft | NeoForge | AE2 (NeoForge) | Jade (compile/runtime, optional) | Build status |
|---|---|---|---|---|
| 1.20.5 | 20.5.21-beta | 18.0.1-alpha | 14.2.2+neoforge | Not built yet (NeoForge 20.5 has no ModDevGradle metadata; needs another dev toolchain) |
| 1.20.6 | 20.6.144 | 18.1.3-alpha | 14.2.3+neoforge | ✅ builds |
| 1.21 | 21.0.167 | 19.0.19-beta | 15.1.6+neoforge | ✅ builds |
| 1.21.1 | 21.1.268 | 19.2.20 | 15.10.6+neoforge | ✅ root project (v1.5.0) |
| 26.1.2 | 26.1.2.130 | 26.1.16-beta | 26.1.12+neoforge | ✅ builds |
| 26.2 | 26.2.0.95 | 26.2.1-alpha | 26.2.10+neoforge | ✅ builds |
| 26.3 | 26.3.0.119 | 26.3.3-alpha | 26.3.5+neoforge | ✅ builds |
| 26.4.1 | 26.4.1.7-beta | 26.4.1-alpha | 26.4.3+neoforge | ✅ builds |

AE2 for 1.20.1–1.20.4 (AE2 15.x–17.x) does not have the 128 cap (raw `FriendlyByteBuf` VarInt count),
so these versions are not ported.

## Building a port

From the repository root:

```powershell
# 1.20.5/1.20.6/1.21 require JDK 21, 26.x requires JDK 25 (Gradle toolchain)
.\gradlew.bat -p versions\1.20.6 build
.\gradlew.bat -p versions\1.21 build
.\gradlew.bat -p versions\26.1.2 build
```

The jar is written to `versions/<mc>/build/libs/patternlimit-1.5.0.jar`.
For the 26.x ports, install JDK 25 (e.g. Temurin 25) and make sure Gradle can detect it
(`org.gradle.java.installations.paths=...` in `~/.gradle/gradle.properties` or `JAVA_HOME`).

## Version-specific source differences

Most code is identical to the root project; only these API changes were adapted:

- **1.20.6**: `new ResourceLocation(namespace, path)` instead of `ResourceLocation.fromNamespaceAndPath(...)`.
- **26.1.2**: `ResourceLocation` → `Identifier`, `GuiGraphics` → `GuiGraphicsExtractor` (`extractRenderState`),
  `FMLEnvironment.getDist()`, `PermissionSet`/`Permissions.COMMANDS_GAMEMASTER`, `NameAndId`, `player.level()`,
  `ResourceKey.identifier()`.
- **26.2 / 26.3**: `Minecraft.setScreenAndShow(...)`; 26.3+ uses `ModConfig.Type.LOCAL` instead of `COMMON`.
- **26.4.1**: `Screen.extractRenderState(GuiGraphicsExtractor)` without mouse/partialTick args and local
  suggestion helper instead of the removed `SharedSuggestionProvider`.

Runtime testing (multiplayer/client with AE2 and AE2WTLib) is still to be done for these ports.
