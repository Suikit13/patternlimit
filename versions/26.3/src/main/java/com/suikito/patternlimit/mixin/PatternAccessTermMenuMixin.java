package com.suikito.patternlimit.mixin;

import appeng.api.config.ShowPatternProviders;
import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGrid;
import appeng.helpers.patternprovider.PatternContainer;
import appeng.menu.AEBaseMenu;
import com.suikito.patternlimit.PatternLimitConfig;
import com.suikito.patternlimit.PatternLimitState;
import com.suikito.patternlimit.PatternLimitUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Set;

/**
 * Pattern Access Terminal menu hooks:
 * 1. isVisible: optional "hideAbove" setting hides containers with more than N patterns from the terminal.
 * 2. sendFullUpdate: before AE2 builds the full update packets (which would crash the netty encoder and
 *    disconnect the player with a cryptic "Internal Exception"), check if any visible container exceeds
 *    the configured limit. If so, log full details for admins, remember it for /aepattern status and
 *    disconnect the player with a clear, translatable message telling them to raise /aepattern limit.
 */
@Mixin(targets = "appeng.menu.implementations.PatternAccessTermMenu")
public abstract class PatternAccessTermMenuMixin {
    @Shadow
    public ShowPatternProviders showPatternProviders;

    @Shadow
    @Final
    private Set<PatternContainer> pinnedHosts;

    @Inject(method = "isVisible(Lappeng/helpers/patternprovider/PatternContainer;)Z",
            at = @At("HEAD"), cancellable = true)
    private void patternlimit$hideAbove(PatternContainer container, CallbackInfoReturnable<Boolean> cir) {
        if (container != null && PatternLimitUtil.isContainerHidden(container)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "sendFullUpdate(Lappeng/api/networking/IGrid;)V",
            at = @At("HEAD"), cancellable = true)
    private void patternlimit$checkBeforeFullUpdate(IGrid grid, CallbackInfo ci) {
        if (grid == null) {
            return;
        }
        int limit = PatternLimitConfig.get();
        PatternContainer worst = null;
        int worstCount = -1;
        for (Class<?> machineClass : grid.getMachineClasses()) {
            if (machineClass == null || !PatternContainer.class.isAssignableFrom(machineClass)) {
                continue;
            }
            @SuppressWarnings("unchecked")
            Class<PatternContainer> containerClass = (Class<PatternContainer>) machineClass;
            for (PatternContainer container : grid.getActiveMachines(containerClass)) {
                if (container == null || !patternlimit$isVisible(container)) {
                    continue;
                }
                InternalInventory inv = container.getTerminalPatternInventory();
                // A container cannot hold more patterns than it has slots: skip the slot scan
                // entirely when it is dimensioned to stay within the current limit.
                if (inv == null || inv.size() <= limit) {
                    continue;
                }
                int count = PatternLimitUtil.countPatterns(inv);
                if (count > limit && count > worstCount) {
                    worst = container;
                    worstCount = count;
                }
            }
        }
        if (worst == null) {
            return;
        }
        String name = PatternLimitUtil.containerName(worst);
        String location = PatternLimitUtil.containerLocation(worst);
        PatternLimitState.recordOverflow(name, location, worstCount, limit);
        PatternLimitState.LOGGER.warn(
                "Pattern Access Terminal update blocked: container '{}' at {} has {} patterns, which exceeds the configured limit of {}. "
                        + "Raise it with /aepattern limit <value> or set hideAbove in config/patternlimit-common.toml.",
                name, location, worstCount, limit);
        Player player = ((AEBaseMenu) (Object) this).getPlayer();
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.connection != null) {
            serverPlayer.connection.disconnect(Component.translatable(
                    "patternlimit.disconnect.too_many", name, worstCount, limit));
        }
        ci.cancel();
    }

    private boolean patternlimit$isVisible(PatternContainer container) {
        boolean visibleInTerminal = container.isVisibleInTerminal();
        ShowPatternProviders shown = this.showPatternProviders;
        if (shown == null) {
            shown = ShowPatternProviders.VISIBLE;
        }
        switch (shown) {
            case NOT_FULL:
                return visibleInTerminal && (this.pinnedHosts.contains(container) || !patternlimit$isFull(container));
            case ALL:
                return true;
            case VISIBLE:
            default:
                return visibleInTerminal;
        }
    }

    private static boolean patternlimit$isFull(PatternContainer container) {
        InternalInventory inv = container.getTerminalPatternInventory();
        if (inv == null) {
            return false;
        }
        int size = inv.size();
        for (int i = 0; i < size; i++) {
            if (inv.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }
}
