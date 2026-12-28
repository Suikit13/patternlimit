package com.suikito.patternlimit;

import com.suikito.patternlimit.client.ClientLimitState;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Server -> client sync of the configured limit (purely informational on the client:
 * the server always uses its own value to encode the Pattern Access Terminal packets).
 */
public final class PatternLimitNetwork {
    private PatternLimitNetwork() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(PatternLimitNetwork::onRegisterPayloads);
        NeoForge.EVENT_BUS.addListener(PatternLimitNetwork::onPlayerLogin);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        // Version 2: payload now also carries hideAbove. Optional channel: older/newer mismatched
        // clients simply do not receive the sync instead of failing to decode it.
        PayloadRegistrar registrar = event.registrar("2").optional();
        registrar.playToClient(SyncLimitPayload.TYPE, SyncLimitPayload.STREAM_CODEC, PatternLimitNetwork::onSync);
    }

    private static void onSync(SyncLimitPayload payload, IPayloadContext context) {
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ClientLimitState.setServerLimit(payload.limit(), payload.hideAbove());
        }
    }

    private static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendTo(player);
        }
    }

    public static void sendTo(ServerPlayer player) {
        if (player == null || player.connection == null) {
            return;
        }
        try {
            if (((net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension) player.connection)
                    .hasChannel(SyncLimitPayload.TYPE)) {
                PacketDistributor.sendToPlayer(player,
                        new SyncLimitPayload(PatternLimitConfig.get(), PatternLimitConfig.getHideAbove()));
            }
        } catch (RuntimeException e) {
            PatternLimitState.LOGGER.debug("Could not send limit sync to {}: {}", player.getName().getString(), e.toString());
        }
    }

    public static void broadcast() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) {
            return;
        }
        server.execute(() -> {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                sendTo(player);
            }
        });
    }
}
