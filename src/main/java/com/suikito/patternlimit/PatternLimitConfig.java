package com.suikito.patternlimit;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PatternLimitConfig {
    public static final int MIN = 128;
    public static final int MAX = 16384;
    public static final int DEFAULT = 2048;
    public static final int STEP = 64;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_PATTERNS;
    public static final ModConfigSpec.IntValue HIDE_ABOVE;

    private static volatile int current = DEFAULT;
    private static volatile boolean syncedFromConfig = false;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MAX_PATTERNS = builder
                .comment(
                        "Nombre maximum de patterns non vides qu'un conteneur (Quantum CPU, pattern provider...)",
                        "peut envoyer au Pattern Access Terminal d'AE2 sans provoquer de deconnexion.",
                        "Plage : 128 a 16384 (pas de 64). Valeur par defaut : 2048.",
                        "En multijoueur, le client et le serveur doivent utiliser la meme valeur."
                )
                .defineInRange("maxPatterns", DEFAULT, MIN, MAX);
        HIDE_ABOVE = builder
                .comment(
                        "Masque du Pattern Access Terminal les conteneurs qui contiennent plus de N patterns.",
                        "0 = desactive (par defaut). Plage : 0 a 16384.",
                        "Utile pour les serveurs qui veulent garder le terminal utilisable sans augmenter la limite."
                )
                .defineInRange("hideAbove", 0, 0, MAX);
        SPEC = builder.build();
    }

    private PatternLimitConfig() {
    }

    public static void register(ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC, "patternlimit-common.toml");
    }

    public static void onConfigChanged(ModConfigEvent event) {
        if (event.getConfig().getSpec() == SPEC) {
            current = MAX_PATTERNS.getAsInt();
            syncedFromConfig = true;
            PatternLimitNetwork.broadcast();
        }
    }

    /**
     * Re-reads the config values (used by /aepattern reload). NeoForge also reloads the file
     * automatically when it changes on disk; this just clears the cached values and notifies clients.
     */
    public static int reload() {
        if (SPEC.isLoaded()) {
            MAX_PATTERNS.clearCache();
            HIDE_ABOVE.clearCache();
            current = MAX_PATTERNS.getAsInt();
            syncedFromConfig = true;
        }
        PatternLimitNetwork.broadcast();
        return current;
    }

    public static int getHideAbove() {
        if (SPEC.isLoaded()) {
            try {
                return HIDE_ABOVE.getAsInt();
            } catch (RuntimeException ignored) {
                // Config not available, treat as disabled.
            }
        }
        return 0;
    }

    public static int get() {
        if (!syncedFromConfig && SPEC.isLoaded()) {
            try {
                current = MAX_PATTERNS.getAsInt();
                syncedFromConfig = true;
            } catch (RuntimeException ignored) {
                // Config not available yet, keep the default.
            }
        }
        return current;
    }

    /**
     * Clamps the value to [MIN, MAX] and snaps it to the nearest multiple of STEP above MIN.
     */
    public static int snap(int value) {
        int clamped = Math.max(MIN, Math.min(MAX, value));
        int steps = (int) Math.round((clamped - MIN) / (double) STEP);
        int snapped = MIN + steps * STEP;
        return Math.max(MIN, Math.min(MAX, snapped));
    }

    public static void set(int value) {
        int snapped = snap(value);
        current = snapped;
        syncedFromConfig = true;
        if (SPEC.isLoaded()) {
            MAX_PATTERNS.set(snapped);
        }
    }

    public static void save() {
        if (SPEC.isLoaded()) {
            MAX_PATTERNS.save();
        }
    }
}
