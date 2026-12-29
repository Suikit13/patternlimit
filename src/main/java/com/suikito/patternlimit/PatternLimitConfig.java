package com.suikito.patternlimit;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class PatternLimitConfig {
    public static final int MIN = 128;
    /** Normal maximum (slider, /aepattern limit, decode of standard clients). */
    public static final int MAX = 16384;
    /**
     * Absolute maximum: slot indexes in the AE2 packet are SHORTs, so 32704 is the highest
     * multiple of 64 that fits. Values above {@link #MAX} are only accepted through
     * /aepattern limit &lt;value&gt; followed by /aepattern limit confirm.
     */
    public static final int ABSOLUTE_MAX = 32704;
    public static final int DEFAULT = 2048;
    public static final int STEP = 64;

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue MAX_PATTERNS;
    public static final ModConfigSpec.IntValue HIDE_ABOVE;

    private static volatile int current = DEFAULT;
    private static volatile int hideAbove = 0;
    private static volatile boolean syncedFromConfig = false;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        MAX_PATTERNS = builder
                .comment(
                        "Nombre maximum de patterns non vides qu'un conteneur (Quantum CPU, pattern provider...)",
                        "peut envoyer au Pattern Access Terminal d'AE2 sans provoquer de deconnexion.",
                        "Plage normale : 128 a 16384 (pas de 64). Valeur par defaut : 2048.",
                        "Les valeurs au-dessus de 16384 (jusqu'a 32704) sont des limites hautes non standard :",
                        "en jeu, elles ne s'appliquent que via /aepattern limit <valeur> puis /aepattern limit confirm.",
                        "En multijoueur, le client et le serveur doivent utiliser la meme valeur."
                )
                .defineInRange("maxPatterns", DEFAULT, MIN, ABSOLUTE_MAX);
        HIDE_ABOVE = builder
                .comment(
                        "Masque du Pattern Access Terminal les conteneurs qui contiennent plus de N patterns.",
                        "0 = desactive (par defaut). Plage : 0 a 32704.",
                        "Utile pour les serveurs qui veulent garder le terminal utilisable sans augmenter la limite."
                )
                .defineInRange("hideAbove", 0, 0, ABSOLUTE_MAX);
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
            hideAbove = HIDE_ABOVE.getAsInt();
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
            hideAbove = HIDE_ABOVE.getAsInt();
            syncedFromConfig = true;
        }
        PatternLimitNetwork.broadcast();
        return current;
    }

    public static int getHideAbove() {
        ensureLoaded();
        return hideAbove;
    }

    public static int get() {
        ensureLoaded();
        return current;
    }

    /** Reads both cached values from the config once it is loaded. */
    private static void ensureLoaded() {
        if (!syncedFromConfig && SPEC.isLoaded()) {
            try {
                current = MAX_PATTERNS.getAsInt();
                hideAbove = HIDE_ABOVE.getAsInt();
                syncedFromConfig = true;
            } catch (RuntimeException ignored) {
                // Config not available yet, keep the defaults.
            }
        }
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

    /**
     * Clamps the value to [MIN, ABSOLUTE_MAX] and snaps it to the nearest multiple of STEP above MIN.
     * Only use after the explicit /aepattern limit confirm step for values above MAX.
     */
    public static int snapUnsafe(int value) {
        int clamped = Math.max(MIN, Math.min(ABSOLUTE_MAX, value));
        int steps = (int) Math.round((clamped - MIN) / (double) STEP);
        int snapped = MIN + steps * STEP;
        return Math.max(MIN, Math.min(ABSOLUTE_MAX, snapped));
    }

    /** Snaps a hideAbove value to 0 (disabled) or a multiple of STEP up to ABSOLUTE_MAX. */
    public static int snapHideAbove(int value) {
        int clamped = Math.max(0, Math.min(ABSOLUTE_MAX, value));
        if (clamped < STEP / 2) {
            return 0;
        }
        int steps = (int) Math.round(clamped / (double) STEP);
        return Math.min(ABSOLUTE_MAX, steps * STEP);
    }

    /** Sets hideAbove (0 disables hiding, anything else is clamped to [0, ABSOLUTE_MAX]). */
    public static void setHideAbove(int value) {
        int clamped = Math.max(0, Math.min(ABSOLUTE_MAX, value));
        HIDE_ABOVE.set(clamped);
        hideAbove = clamped;
    }

    /** Normal setter: always stays within [MIN, MAX] (values above MAX are clamped down to MAX). */
    public static void set(int value) {
        setRaw(snap(value));
    }

    /** Setter used after the confirmation step: accepts the whole [MIN, ABSOLUTE_MAX] range. */
    public static void setUnsafe(int value) {
        setRaw(snapUnsafe(value));
    }

    private static void setRaw(int snapped) {
        current = snapped;
        syncedFromConfig = true;
        if (SPEC.isLoaded()) {
            MAX_PATTERNS.set(snapped);
        }
    }

    public static void save() {
        if (SPEC.isLoaded()) {
            MAX_PATTERNS.save();
            HIDE_ABOVE.save();
        }
    }
}
