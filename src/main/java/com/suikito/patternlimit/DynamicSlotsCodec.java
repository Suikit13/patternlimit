package com.suikito.patternlimit;

import io.netty.handler.codec.EncoderException;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntFunction;

/**
 * Same wire format as AE2's SLOTS_STREAM_CODEC (slot index -> ItemStack),
 * but the maximum number of entries is read from our config at encode time
 * so the slider takes effect immediately without restarting the game.
 */
public final class DynamicSlotsCodec implements StreamCodec<RegistryFriendlyByteBuf, Int2ObjectMap<ItemStack>> {
    private final StreamCodec<RegistryFriendlyByteBuf, Int2ObjectMap<ItemStack>> delegate;

    public DynamicSlotsCodec(
            IntFunction<? extends Int2ObjectMap<ItemStack>> factory,
            StreamCodec<? super RegistryFriendlyByteBuf, Integer> keyCodec,
            StreamCodec<? super RegistryFriendlyByteBuf, ItemStack> valueCodec) {
        // The decoded count comes from the network: never use an unbounded value for it.
        // It is capped at the mod's absolute maximum (32704, the highest multiple of 64 that fits
        // in the SHORT slot index space). Normal values stay <= 16384; higher values require the
        // two-step /aepattern limit <value> + /aepattern limit confirm flow on the server.
        this.delegate = ByteBufCodecs.map(factory, keyCodec, valueCodec, PatternLimitConfig.ABSOLUTE_MAX);
    }

    @Override
    public Int2ObjectMap<ItemStack> decode(RegistryFriendlyByteBuf buf) {
        return this.delegate.decode(buf);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buf, Int2ObjectMap<ItemStack> slots) {
        int limit = PatternLimitConfig.get();
        if (slots.size() > limit) {
            throw new EncoderException("Pattern Access Terminal: " + slots.size()
                    + " elements exceeded max size of: " + limit
                    + " (Pattern Access Limit mod: raise 'maxPatterns' in the config or use /aepattern limit)");
        }
        this.delegate.encode(buf, slots);
    }
}
