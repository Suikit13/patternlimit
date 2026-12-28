package com.suikito.patternlimit;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server -> client: tells the client which limit and hideAbove value the server currently uses.
 * Only used to display the correct values in the config screen / tooltips on remote servers.
 */
public record SyncLimitPayload(int limit, int hideAbove) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncLimitPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PatternLimitMod.MOD_ID, "sync_limit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLimitPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, SyncLimitPayload::limit,
                    ByteBufCodecs.VAR_INT, SyncLimitPayload::hideAbove,
                    SyncLimitPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
