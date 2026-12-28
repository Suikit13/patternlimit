package com.suikito.patternlimit.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Adds the current Pattern Access Terminal limit to the item tooltip of AE2's
 * "ME Pattern Access Terminal" item.
 */
public final class PatternLimitTooltip {
    private PatternLimitTooltip() {
    }

    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack == null || stack.isEmpty()) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if ("ae2".equals(id.getNamespace()) && "pattern_access_terminal".equals(id.getPath())) {
            event.getToolTip().add(Component.translatable("patternlimit.tooltip.limit", ClientLimitState.displayLimit())
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
