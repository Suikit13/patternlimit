package com.suikito.patternlimit;

import com.suikito.patternlimit.client.ClientSetup;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(PatternLimitMod.MOD_ID)
public final class PatternLimitMod {
    public static final String MOD_ID = "patternlimit";

    public PatternLimitMod(IEventBus modEventBus, ModContainer modContainer) {
        PatternLimitConfig.register(modContainer);
        modEventBus.addListener(ModConfigEvent.Loading.class, PatternLimitConfig::onConfigChanged);
        modEventBus.addListener(ModConfigEvent.Reloading.class, PatternLimitConfig::onConfigChanged);
        PatternLimitNetwork.register(modEventBus);
        NeoForge.EVENT_BUS.addListener(PatternLimitCommand::onRegisterCommands);

        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            ClientSetup.register(modContainer);
        }
    }
}
