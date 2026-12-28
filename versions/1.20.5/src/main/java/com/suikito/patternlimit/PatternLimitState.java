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

    /** High-limit request waiting for /aepattern limit confirm (60 second lifetime). */
    public record PendingHighLimit(int value, long expiresAt, String requester) {
        public boolean isExpired() {
            return System.currentTimeMillis() > expiresAt;
        }
    }

    public static final long PENDING_TIMEOUT_MS = 60_000L;
    private static volatile PendingHighLimit pendingHighLimit;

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

    public static void setPendingHighLimit(int value, String requester) {
        pendingHighLimit = new PendingHighLimit(value, System.currentTimeMillis() + PENDING_TIMEOUT_MS,
                requester == null ? "?" : requester);
    }

    /** Returns the pending request if it exists and has not expired (does not consume it). */
    public static PendingHighLimit peekPendingHighLimit() {
        PendingHighLimit pending = pendingHighLimit;
        if (pending == null || pending.isExpired()) {
            if (pending != null) {
                pendingHighLimit = null;
            }
            return null;
        }
        return pending;
    }

    /** Consumes the pending request if it is valid; returns null when missing or expired. */
    public static PendingHighLimit takeValidPendingHighLimit() {
        PendingHighLimit pending = peekPendingHighLimit();
        pendingHighLimit = null;
        return pending;
    }

    public static void clearPendingHighLimit() {
        pendingHighLimit = null;
    }
}
