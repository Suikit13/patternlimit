package com.suikito.patternlimit;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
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
 *   /aepattern limit reset      -> resets to the default (2048)
 *   /aepattern limit auto       -> uses the maximum supported limit (16384)
 *   /aepattern status           -> limit, hideAbove setting and last blocked terminal
 *   /aepattern reload           -> re-reads the config file and re-syncs connected clients
 *
 * Requires permission level 2 (ops / console). The owner of a singleplayer world can also use it
 * even when cheats are disabled.
 */
public final class PatternLimitCommand {
    private static final SuggestionProvider<CommandSourceStack> VALUE_SUGGESTIONS = (context, builder) ->
            SharedSuggestionProvider.suggest(
                    new String[]{"128", "256", "512", "1024", "2048", "4096", "8192", "16384",
                            "20480", "24576", "28672", "32704"},
                    builder);

    private PatternLimitCommand() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("aepattern")
                .requires(PatternLimitCommand::canUse)
                .then(Commands.literal("limit")
                        .executes(context -> show(context.getSource()))
                        .then(Commands.literal("reset")
                                .executes(context -> set(context.getSource(), PatternLimitConfig.DEFAULT, false)))
                        .then(Commands.literal("auto")
                                .executes(context -> set(context.getSource(), PatternLimitConfig.MAX, true)))
                        .then(Commands.literal("confirm")
                                .executes(context -> confirm(context.getSource())))
                        .then(Commands.argument("value",
                                        IntegerArgumentType.integer(PatternLimitConfig.MIN, PatternLimitConfig.ABSOLUTE_MAX))
                                .suggests(VALUE_SUGGESTIONS)
                                .executes(context -> request(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "value")))))
                .then(Commands.literal("confirm")
                        .executes(context -> confirm(context.getSource())))
                .then(Commands.literal("status")
                        .executes(context -> status(context.getSource())))
                .then(Commands.literal("reload")
                        .executes(context -> reload(context.getSource()))));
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

    /**
     * /aepattern limit &lt;value&gt;: normal values (128..16384) apply immediately. Values above the
     * normal maximum (up to 32704) are NOT applied directly: they are stored as a pending request
     * that must be confirmed within 60 seconds with /aepattern limit confirm.
     */
    private static int request(CommandSourceStack source, int requested) {
        if (requested > PatternLimitConfig.MAX) {
            int target = PatternLimitConfig.snapUnsafe(requested);
            PatternLimitState.setPendingHighLimit(target, source.getTextName());
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.confirm.required",
                    target, PatternLimitConfig.MAX), false);
            return 0;
        }
        return set(source, requested, false);
    }

    private static int confirm(CommandSourceStack source) {
        PatternLimitState.PendingHighLimit pending = PatternLimitState.takeValidPendingHighLimit();
        if (pending == null) {
            source.sendFailure(Component.translatable("commands.patternlimit.confirm.none"));
            return 0;
        }
        int value = PatternLimitConfig.snapUnsafe(pending.value());
        PatternLimitConfig.setUnsafe(value);
        PatternLimitConfig.save();
        PatternLimitState.clearOverflow();
        PatternLimitNetwork.broadcast();
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.set", value), true);
        source.sendSuccess(() -> Component.literal("Confirmed high limit (> " + PatternLimitConfig.MAX
                + " patterns, requested by " + pending.requester()
                + "). Very large lists can produce huge packets; make sure every client has the mod installed.")
                .withStyle(ChatFormatting.GRAY), false);
        return value;
    }

    private static int set(CommandSourceStack source, int requested, boolean auto) {
        int snapped = PatternLimitConfig.snap(requested);
        PatternLimitConfig.set(snapped);
        PatternLimitConfig.save();
        PatternLimitState.clearOverflow();
        PatternLimitState.clearPendingHighLimit();
        PatternLimitNetwork.broadcast();
        if (snapped != requested) {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.set.snapped", snapped, requested), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.set", snapped), true);
        }
        if (auto) {
            source.sendSuccess(() -> Component.literal("Auto mode: using the maximum supported limit (" + snapped + " patterns).")
                    .withStyle(ChatFormatting.GRAY), false);
        }
        return snapped;
    }

    private static int reload(CommandSourceStack source) {
        int limit = PatternLimitConfig.reload();
        PatternLimitState.clearOverflow();
        PatternLimitState.clearPendingHighLimit();
        source.sendSuccess(() -> Component.literal("Config reloaded.").withStyle(ChatFormatting.GRAY), false);
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.show", limit), false);
        return limit;
    }

    private static int status(CommandSourceStack source) {
        int limit = PatternLimitConfig.get();
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.show", limit), false);
        int hide = PatternLimitConfig.getHideAbove();
        if (limit > PatternLimitConfig.MAX) {
            source.sendSuccess(() -> Component.literal("Note: " + limit
                    + " is a confirmed high limit (normal maximum: " + PatternLimitConfig.MAX + ").")
                    .withStyle(ChatFormatting.GOLD), false);
        }
        source.sendSuccess(() -> Component.literal("hideAbove: " + (hide > 0
                ? hide + " patterns (larger containers are hidden from the Pattern Access Terminal)"
                : "disabled (0)")).withStyle(ChatFormatting.GRAY), false);
        PatternLimitState.PendingHighLimit pending = PatternLimitState.peekPendingHighLimit();
        if (pending != null) {
            long seconds = Math.max(0L, (pending.expiresAt() - System.currentTimeMillis()) / 1000L);
            source.sendSuccess(() -> Component.literal("Pending high limit: " + pending.value()
                    + " patterns (requested by " + pending.requester() + "), run /aepattern limit confirm within "
                    + seconds + "s to apply it.").withStyle(ChatFormatting.YELLOW), false);
        }
        PatternLimitState.Overflow last = PatternLimitState.getLastOverflow();
        if (last == null) {
            source.sendSuccess(() -> Component.literal("No container has been blocked since the last limit change.")
                    .withStyle(ChatFormatting.GRAY), false);
        } else {
            String time = java.time.Instant.ofEpochMilli(last.time()).atZone(java.time.ZoneId.systemDefault())
                    .toLocalTime().withNano(0).toString();
            source.sendSuccess(() -> Component.literal("Last blocked terminal: '" + last.container() + "' at "
                    + last.location() + " - " + last.count() + " patterns (limit was " + last.limit() + ") at " + time)
                    .withStyle(ChatFormatting.GRAY), false);
        }
        return limit;
    }
}
