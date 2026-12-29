package com.suikito.patternlimit;

import appeng.api.inventories.InternalInventory;
import appeng.helpers.patternprovider.PatternContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Small helpers shared by the Pattern Access Terminal mixin, the Jade plugin and the commands.
 */
public final class PatternLimitUtil {
    private PatternLimitUtil() {
    }

    /** Number of non-empty pattern slots in an inventory. */
    public static int countPatterns(InternalInventory inv) {
        if (inv == null) {
            return 0;
        }
        int count = 0;
        int size = inv.size();
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack != null && !stack.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    /** True when hideAbove is enabled and the container holds more patterns than hideAbove. */
    public static boolean isContainerHidden(PatternContainer container) {
        int hideAbove = PatternLimitConfig.getHideAbove();
        if (hideAbove <= 0 || container == null) {
            return false;
        }
        InternalInventory inv = container.getTerminalPatternInventory();
        if (inv == null) {
            return false;
        }
        int size = inv.size();
        if (size <= hideAbove) {
            // Even if every slot were filled, the container could not exceed hideAbove.
            return false;
        }
        int count = 0;
        for (int i = 0; i < size; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack != null && !stack.isEmpty()) {
                count++;
                if (count > hideAbove) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Human-readable name of a pattern container (group name, or class name as fallback). */
    public static String containerName(PatternContainer container) {
        if (container == null) {
            return "?";
        }
        try {
            var group = container.getTerminalGroup();
            if (group != null && group.name() != null) {
                String name = group.name().getString();
                if (!name.isEmpty()) {
                    return name;
                }
            }
        } catch (RuntimeException ignored) {
            // fall through to class name
        }
        return container.getClass().getSimpleName();
    }

    /** Position/dimension of a block-entity based container, or a fallback description. */
    public static String containerLocation(PatternContainer container) {
        if (container instanceof BlockEntity be) {
            BlockPos pos = be.getBlockPos();
            String dim = "?";
            try {
                if (be.getLevel() != null) {
                    ResourceLocation key = be.getLevel().dimension().location();
                    dim = key.toString();
                }
            } catch (RuntimeException ignored) {
                // keep "?"
            }
            return dim + " @ " + pos.getX() + ", " + pos.getY() + ", " + pos.getZ();
        }
        if (container != null) {
            return container.getClass().getSimpleName();
        }
        return "?";
    }
}
