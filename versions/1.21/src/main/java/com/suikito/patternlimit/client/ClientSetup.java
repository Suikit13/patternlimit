package com.suikito.patternlimit.client;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;

public final class ClientSetup {
    private ClientSetup() {
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerExtensionPoint(IConfigScreenFactory.class,
                (container, parent) -> new PatternLimitConfigScreen(parent));
        NeoForge.EVENT_BUS.addListener(PatternLimitTooltip::onItemTooltip);
    }
}
