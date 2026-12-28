package com.suikito.patternlimit.client;

import appeng.helpers.patternprovider.PatternContainer;
import com.suikito.patternlimit.PatternLimitMod;
import com.suikito.patternlimit.PatternLimitUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Jade block component: shows how many patterns a container holds and the current terminal limit.
 */
public final class PatternContainerProvider implements IBlockComponentProvider {
    public static final PatternContainerProvider INSTANCE = new PatternContainerProvider();
    private static final ResourceLocation UID =
            ResourceLocation.fromNamespaceAndPath(PatternLimitMod.MOD_ID, "container_patterns");

    private PatternContainerProvider() {
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        if (accessor.getBlockEntity() instanceof PatternContainer container) {
            int count = PatternLimitUtil.countPatterns(container.getTerminalPatternInventory());
            tooltip.add(Component.translatable("patternlimit.tooltip.container", count, ClientLimitState.displayLimit()));
        }
    }
}
