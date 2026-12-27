package com.suikito.patternlimit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared diagnostics: keeps the last container that was blocked because it exceeded the limit,
 * so /aepattern status can report it, and exposes the mod logger.
 */
public final class PatternLimitState {
    public static final Logger LOGGER = LoggerFactory.getLogger("patternlimit");

    public record Overflow(String container, String location, int count, int limit, long time) {
    }

    private static volatile Overflow lastOverflow;

    private PatternLimitState() {
    }

    public static void recordOverflow(String container, String location, int count, int limit) {
        lastOverflow = new Overflow(container, location, count, limit, System.currentTimeMillis());
    }

    public static Overflow getLastOverflow() {
        return lastOverflow;
    }

    public static void clearOverflow() {
        lastOverflow = null;
    }
}
