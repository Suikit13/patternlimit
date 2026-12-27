package com.suikito.patternlimit;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server -> client: tells the client which limit the server currently uses.
 * Only used to display the correct value in the config screen / tooltips on remote servers.
 */
public record SyncLimitPayload(int limit) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncLimitPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(PatternLimitMod.MOD_ID, "sync_limit"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncLimitPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_INT, SyncLimitPayload::limit, SyncLimitPayload::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
