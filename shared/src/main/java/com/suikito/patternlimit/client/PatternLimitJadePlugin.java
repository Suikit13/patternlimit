package com.suikito.patternlimit.client;

import com.suikito.patternlimit.PatternLimitMod;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Optional Jade integration: adds a "Patterns: X (limit: Y)" line to blocks that expose
 * a PatternContainer (Quantum CPU, pattern providers, ...). Only loaded when Jade is installed.
 */
@WailaPlugin(PatternLimitMod.MOD_ID)
public final class PatternLimitJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerBlockComponent(PatternContainerProvider.INSTANCE, Block.class);
    }
}
