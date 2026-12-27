package com.suikito.patternlimit.client;

import com.suikito.patternlimit.PatternLimitConfig;
import net.minecraft.client.Minecraft;

/**
 * Client-side copy of the limit sent by a remote server (see SyncLimitPayload).
 * Only meaningful on a client connected to a dedicated server; in singleplayer / LAN host
 * the local config is authoritative.
 */
public final class ClientLimitState {
    private static volatile int serverLimit = -1;

    private ClientLimitState() {
    }

    public static void setServerLimit(int limit) {
        serverLimit = limit;
    }

    public static int getServerLimit() {
        return serverLimit;
    }

    public static boolean hasServerLimit() {
        return serverLimit > 0;
    }

    /** True when connected to a remote server (not singleplayer / LAN host). */
    public static boolean isRemoteServer() {
        Minecraft mc = Minecraft.getInstance();
        return mc != null && mc.level != null && mc.getConnection() != null && !mc.hasSingleplayerServer();
    }

    /** Limit to display to the player: the remote server's value if synced, otherwise the local config. */
    public static int displayLimit() {
        if (isRemoteServer() && serverLimit > 0) {
            return serverLimit;
        }
        return PatternLimitConfig.get();
    }
}
