package com.suikito.patternlimit;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.IntegerArgument;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.List;

/**
 * Server-side admin commands:
 *   /aepattern limit                      -> shows the current limit
 *   /aepattern limit &lt;value&gt;            -> sets the limit (128..16384, rounded to a multiple of 64) and saves the config
 *   /aepattern limit reset                -> resets to the default (2048)
 *   /aepattern limit auto                 -> uses the maximum supported limit (16384)
 *   /aepattern limit confirm              -> applies a pending high limit (&gt; 16384)
 *   /aepattern hideabove [&lt;value&gt;|off]    -> shows or changes hideAbove (0/off disables hiding)
 *   /aepattern scan [radius]              -> lists pattern containers around the command source
 *   /aepattern status                     -> limit, hideAbove setting and last blocked terminal
 *   /aepattern reload                     -> re-reads the config file and re-syncs connected clients
 *
 * Requires permission level 2 (ops / console). The owner of a singleplayer world can also use it
 * even when cheats are disabled.
 */
public final class PatternLimitCommand {
    private static final int DEFAULT_SCAN_RADIUS = 32;
    private static final int MAX_SCAN_RADIUS = 128;
    private static final int SCAN_DISPLAY_LIMIT = 10;

    private static final SuggestionProvider<CommandSourceStack> VALUE_SUGGESTIONS =
            SuggestionProviders.serverOnly((server, context, builder) -> suggestStrings(
                    new String[]{"128", "256", "512", "1024", "2048", "4096", "8192", "16384",
                            "20480", "24576", "28672", "32704"},
                    builder));

    private static final SuggestionProvider<CommandSourceStack> HIDE_SUGGESTIONS =
            SuggestionProviders.serverOnly((server, context, builder) -> suggestStrings(
                    new String[]{"0", "128", "256", "512", "1024", "2048", "4096", "8192", "16384",
                            "24576", "32704"},
                    builder));

    private PatternLimitCommand() {
    }

    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("aepattern")
                .requires(Commands.hasPermission(net.minecraft.commands.CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("limit")
                        .executes(context -> show(context.getSource()))
                        .then(Commands.literal("reset")
                                .executes(context -> set(context.getSource(), PatternLimitConfig.DEFAULT, false)))
                        .then(Commands.literal("auto")
                                .executes(context -> set(context.getSource(), PatternLimitConfig.MAX, true)))
                        .then(Commands.literal("confirm")
                                .executes(context -> confirm(context.getSource())))
                        .then(Commands.argument("value",
                                        IntegerArgument.integer(PatternLimitConfig.MIN, PatternLimitConfig.ABSOLUTE_MAX))
                                .suggests(VALUE_SUGGESTIONS)
                                .executes(context -> request(context.getSource(),
                                        IntegerArgument.getInteger(context, "value")))))
                .then(Commands.literal("confirm")
                        .executes(context -> confirm(context.getSource())))
                .then(Commands.literal("hideabove")
                        .executes(context -> showHideAbove(context.getSource()))
                        .then(Commands.literal("off")
                                .executes(context -> setHideAbove(context.getSource(), 0)))
                        .then(Commands.argument("value",
                                        IntegerArgument.integer(0, PatternLimitConfig.ABSOLUTE_MAX))
                                .suggests(HIDE_SUGGESTIONS)
                                .executes(context -> setHideAbove(context.getSource(),
                                        IntegerArgument.getInteger(context, "value")))))
                .then(Commands.literal("scan")
                        .executes(context -> scan(context.getSource(), DEFAULT_SCAN_RADIUS))
                        .then(Commands.argument("radius", IntegerArgument.integer(1, MAX_SCAN_RADIUS))
                                .suggests(SuggestionProviders.serverOnly((server, context, builder) -> suggestStrings(
                                        new String[]{"16", "32", "64", "128"}, builder)))
                                .executes(context -> scan(context.getSource(),
                                        IntegerArgument.getInteger(context, "radius")))))
                .then(Commands.literal("status")
                        .executes(context -> status(context.getSource())))
                .then(Commands.literal("reload")
                        .executes(context -> reload(context.getSource()))));
    }

    private static boolean canUse(CommandSourceStack source) {
        if (source.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)) {
            return true;
        }
        ServerPlayer player = source.getPlayer();
        return player != null && source.getServer().isSingleplayerOwner(new net.minecraft.server.players.NameAndId(player.getGameProfile()));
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
        warnExceedingContainers(source, value);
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
        warnExceedingContainers(source, snapped);
        return snapped;
    }

    private static int showHideAbove(CommandSourceStack source) {
        int hide = PatternLimitConfig.getHideAbove();
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.hideabove.show", hide), false);
        return hide;
    }

    private static int setHideAbove(CommandSourceStack source, int value) {
        PatternLimitConfig.setHideAbove(value);
        PatternLimitConfig.save();
        PatternLimitNetwork.broadcast();
        int applied = PatternLimitConfig.getHideAbove();
        if (applied <= 0) {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.hideabove.off"), true);
        } else {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.hideabove.set", applied), true);
        }
        return applied;
    }

    private static int scan(CommandSourceStack source, int radius) {
        var level = source.getLevel();
        var center = BlockPos.containing(source.getPosition());
        List<PatternLimitScanner.ContainerInfo> all = PatternLimitScanner.scan(level, center, radius);
        int limit = PatternLimitConfig.get();
        int hide = PatternLimitConfig.getHideAbove();
        long withPatterns = all.stream().filter(info -> info.count() > 0).count();
        final int total = all.size();
        final int nonEmpty = (int) withPatterns;
        source.sendSuccess(() -> Component.translatable("commands.patternlimit.scan.header",
                radius, total, nonEmpty, limit, hide).withStyle(ChatFormatting.GRAY), false);
        if (nonEmpty == 0) {
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.scan.none", radius)
                    .withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        int shown = 0;
        int skipped = 0;
        for (PatternLimitScanner.ContainerInfo info : all) {
            if (info.count() <= 0) {
                continue;
            }
            if (shown >= SCAN_DISPLAY_LIMIT) {
                skipped++;
                continue;
            }
            shown++;
            boolean exceeds = info.count() > limit;
            boolean hidden = hide > 0 && info.count() > hide;
            String flags = (exceeds ? " [exceeds limit]" : "") + (hidden ? " [hidden by hideAbove]" : "");
            String line = " - " + info.name() + " at " + info.pos().getX() + ", " + info.pos().getY() + ", "
                    + info.pos().getZ() + ": " + info.count() + " patterns" + flags;
            ChatFormatting color = exceeds ? ChatFormatting.RED : hidden ? ChatFormatting.GOLD : ChatFormatting.GRAY;
            source.sendSuccess(() -> Component.literal(line).withStyle(color), false);
        }
        if (skipped > 0) {
            final int more = skipped;
            source.sendSuccess(() -> Component.literal(" ... and " + more + " more.").withStyle(ChatFormatting.GRAY), false);
        }
        return nonEmpty;
    }

    /**
     * After changing the limit, warns the player if visible pattern containers near them (within
     * DEFAULT_SCAN_RADIUS blocks) now hold more patterns than the new limit: opening the terminal
     * on them would disconnect the player. Containers hidden by hideAbove are ignored.
     */
    private static void warnExceedingContainers(CommandSourceStack source, int newLimit) {
        ServerPlayer player = source.getPlayer();
        if (player == null) {
            return;
        }
        int hide = PatternLimitConfig.getHideAbove();
        List<PatternLimitScanner.ContainerInfo> all = PatternLimitScanner.scan(
                player.level(), player.blockPosition(), DEFAULT_SCAN_RADIUS);
        int count = 0;
        PatternLimitScanner.ContainerInfo largest = null;
        for (PatternLimitScanner.ContainerInfo info : all) {
            if (info.count() > newLimit && (hide <= 0 || info.count() <= hide)) {
                count++;
                if (largest == null || info.count() > largest.count()) {
                    largest = info;
                }
            }
        }
        if (count > 0 && largest != null) {
            final int offending = count;
            final PatternLimitScanner.ContainerInfo worst = largest;
            source.sendSuccess(() -> Component.translatable("commands.patternlimit.warn.overflow",
                    offending, DEFAULT_SCAN_RADIUS, newLimit, worst.name(), worst.count())
                    .withStyle(ChatFormatting.RED), false);
        }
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

    private static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestStrings(
            String[] values, com.mojang.brigadier.suggestion.SuggestionsBuilder builder) {
        for (String value : values) {
            builder.suggest(value);
        }
        return builder.buildFuture();
    }
}
