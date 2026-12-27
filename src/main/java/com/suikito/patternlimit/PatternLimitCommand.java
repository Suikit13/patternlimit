package com.suikito.patternlimit;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Server-side admin command:
 *   /aepattern limit            -> shows the current limit
 *   /aepattern limit &lt;value&gt;    -> sets the limit (128..16384, rounded to a multiple of 64) and saves the config
 *
 * Requires permission level 2 (ops / console). The owner of a singleplayer world can also use it
 * even when cheats are disabled.
 */
public final class PatternLimitCommand {
    private static final SuggestionProvider<CommandSourceStack> VALUE_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    new String[]{"128", "256", "512", "1024", "2048", "4096", "8192", "16384"},
                    builder);

    private PatternLimitCommand() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("aepattern")
                .requires(PatternLimitCommand::canUse)
                .then(Commands.literal("limit")
                        .executes(context -> show(context.getSource()))
                        .then(Commands.argument("value",
                                        IntegerArgumentType.integer(PatternLimitConfig.MIN, PatternLimitConfig.MAX))
                                .suggests(VALUE_SUGGESTIONS)
                                .executes(context -> set(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "value"))))));
    }

    private static boolean canUse(CommandSourceStack source) {
        if (source.hasPermission(2)) {
            return true;
        }
        ServerPlayer player = source.getPlayer();
        return player != null && source.getServer().isSingleplayerOwner(player.getGameProfile());
    }

    private static int show(CommandSourceStack source) {
        int limit = PatternLimitConfig.get();
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.show", limit), false);
        return limit;
    }

    private static int set(CommandSourceStack source, int requested) {
        int snapped = PatternLimitConfig.snap(requested);
        PatternLimitConfig.set(snapped);
        PatternLimitConfig.save();
        if (snapped != requested) {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.set.snapped", snapped, requested), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.set", snapped), true);
        }
        return snapped;
    }
}
