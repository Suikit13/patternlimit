package com.suikito.patternlimit.mixin;

import com.suikito.patternlimit.DynamicSlotsCodec;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.IntFunction;

/**
 * AE2 19.2.20 builds SLOTS_STREAM_CODEC in PatternAccessTerminalPacket's static
 * initializer with a hard-coded limit of 128 entries. The Quantum CPU from
 * InsaneAE exposes 1620 pattern slots, so more than 128 filled patterns make
 * encoding the packet fail and disconnect the player.
 *
 * We redirect the ByteBufCodecs.map(...) call that builds SLOTS_STREAM_CODEC and
 * return our own codec whose limit comes from the mod config.
 */
@Mixin(targets = "appeng.core.network.clientbound.PatternAccessTerminalPacket")
public abstract class PatternAccessTerminalPacketMixin {
    @Redirect(
            method = "<clinit>",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/codec/ByteBufCodecs;map(Ljava/util/function/IntFunction;Lnet/minecraft/network/codec/StreamCodec;Lnet/minecraft/network/codec/StreamCodec;I)Lnet/minecraft/network/codec/StreamCodec;"
            )
    )
    private static StreamCodec<RegistryFriendlyByteBuf, Int2ObjectMap<ItemStack>> patternlimit$replaceSlotsCodec(
            IntFunction<? extends Int2ObjectMap<ItemStack>> factory,
            StreamCodec<? super RegistryFriendlyByteBuf, Integer> keyCodec,
            StreamCodec<? super RegistryFriendlyByteBuf, ItemStack> valueCodec,
            int originalMaxSize) {
        return new DynamicSlotsCodec(factory, keyCodec, valueCodec);
    }
}
