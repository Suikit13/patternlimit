package com.suikito.patternlimit.client;

import com.suikito.patternlimit.PatternLimitConfig;
import com.suikito.patternlimit.PatternLimitNetwork;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

public final class PatternLimitConfigScreen extends Screen {
    private static final int TEXT_COLOR = 0xFFFFFFFF;
    private static final int HINT_COLOR = 0xFFA0A0A0;
    private static final int MANAGED_COLOR = 0xFF9FE6FF;
    private static final int MAX_TEXT_WIDTH = 320;
    private static final int SLIDER_WIDTH = 200;

    private final Screen parent;
    private MaxPatternsSlider slider;
    private HideAboveSlider hideSlider;
    private boolean serverManaged;
    private int serverLimit;
    private int serverHideAbove;
    private boolean highLimitManaged;
    private int highLimitValue;
    private boolean syncPending;
    private int syncCooldown;

    public PatternLimitConfigScreen(Screen parent) {
        super(Component.translatable("patternlimit.screen.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;

        this.serverManaged = this.minecraft != null
                && this.minecraft.level != null
                && this.minecraft.getConnection() != null
                && !this.minecraft.hasSingleplayerServer()
                && ClientLimitState.hasServerLimit();
        this.highLimitManaged = false;
        this.slider = null;
        this.hideSlider = null;

        if (this.serverManaged) {
            this.serverLimit = ClientLimitState.getServerLimit();
            this.serverHideAbove = ClientLimitState.getServerHideAbove();
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                    .bounds(centerX - 50, centerY + 18, 100, 20).build());
            return;
        }

        if (PatternLimitConfig.get() > PatternLimitConfig.MAX) {
            // A confirmed high limit (> 16384) is active locally: show it read-only; use
            // /aepattern limit <value> to go back to a normal slider value.
            this.highLimitManaged = true;
            this.highLimitValue = PatternLimitConfig.get();
        } else {
            this.slider = new MaxPatternsSlider(centerX - SLIDER_WIDTH / 2, centerY - 34, SLIDER_WIDTH, 20);
            addRenderableWidget(this.slider);

            addRenderableWidget(Button.builder(Component.translatable("patternlimit.screen.reset"), button -> {
                PatternLimitConfig.set(PatternLimitConfig.DEFAULT);
                this.slider.syncFromConfig();
            }).bounds(centerX - 100, centerY + 18, 200, 20).build());
        }
        this.hideSlider = new HideAboveSlider(centerX - SLIDER_WIDTH / 2, centerY - 8, SLIDER_WIDTH, 20);
        addRenderableWidget(this.hideSlider);

        int doneY = this.highLimitManaged ? centerY + 18 : centerY + 42;
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> onClose())
                .bounds(centerX - 50, doneY, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;
        int y = 30;
        guiGraphics.centeredText(this.font, this.title, centerX, y, TEXT_COLOR);
        y += 22;

        for (FormattedCharSequence line : this.font.split(
                Component.translatable("patternlimit.screen.description"), MAX_TEXT_WIDTH)) {
            guiGraphics.centeredText(this.font, line, centerX, y, HINT_COLOR);
            y += 11;
        }

        int centerY = this.height / 2;
        int sliderX = centerX - SLIDER_WIDTH / 2;
        if (this.serverManaged) {
            guiGraphics.centeredText(this.font,
                    Component.translatable("patternlimit.screen.server_managed", this.serverLimit),
                    centerX, centerY - 24, MANAGED_COLOR);
            Component hideLine = this.serverHideAbove > 0
                    ? Component.translatable("patternlimit.screen.hide_server", this.serverHideAbove)
                    : Component.translatable("patternlimit.screen.hide_server.off");
            guiGraphics.centeredText(this.font, hideLine, centerX, centerY - 6,
                    this.serverHideAbove > 0 ? MANAGED_COLOR : HINT_COLOR);
        } else if (this.highLimitManaged) {
            List<FormattedCharSequence> highLines = this.font.split(Component.translatable(
                    "patternlimit.screen.high_limit", this.highLimitValue, PatternLimitConfig.MAX), MAX_TEXT_WIDTH);
            int hy = centerY - 34 - (highLines.size() - 1) * 5;
            for (FormattedCharSequence line : highLines) {
                guiGraphics.centeredText(this.font, line, centerX, hy, MANAGED_COLOR);
                hy += 11;
            }
            drawHideLabels(guiGraphics, sliderX, centerY);
        } else if (this.slider != null) {
            int maxY = centerY - 34;
            guiGraphics.text(this.font, Integer.toString(PatternLimitConfig.MIN),
                    sliderX - 32, maxY + 6, HINT_COLOR, false);
            guiGraphics.text(this.font, Integer.toString(PatternLimitConfig.MAX),
                    sliderX + SLIDER_WIDTH + 6, maxY + 6, HINT_COLOR, false);
            drawHideLabels(guiGraphics, sliderX, centerY);
        }

        List<FormattedCharSequence> hint = this.font.split(
                Component.translatable("patternlimit.screen.hint"), MAX_TEXT_WIDTH);
        int hintY = this.height - 10 - hint.size() * 10;
        for (FormattedCharSequence line : hint) {
            guiGraphics.centeredText(this.font, line, centerX, hintY, HINT_COLOR);
            hintY += 10;
        }
    }

    private void drawHideLabels(GuiGraphicsExtractor guiGraphics, int sliderX, int centerY) {
        int hideY = centerY - 8;
        guiGraphics.text(this.font, "0", sliderX - 12, hideY + 6, HINT_COLOR, false);
        guiGraphics.text(this.font, Integer.toString(PatternLimitConfig.ABSOLUTE_MAX),
                sliderX + SLIDER_WIDTH + 6, hideY + 6, HINT_COLOR, false);
    }

    @Override
    public void tick() {
        super.tick();
        // Debounce server sync while a slider is being dragged: send at most once every 4 ticks.
        if (this.syncPending && --this.syncCooldown <= 0) {
            this.syncPending = false;
            PatternLimitNetwork.broadcast();
        }
    }

    private void scheduleSync() {
        this.syncPending = true;
        this.syncCooldown = 4;
    }

    @Override
    public void onClose() {
        if (this.syncPending) {
            this.syncPending = false;
            PatternLimitNetwork.broadcast();
        }
        if (!this.serverManaged) {
            PatternLimitConfig.save();
        }
        if (this.minecraft != null) {
            this.minecraft.setScreenAndShow(this.parent);
        }
    }

    private final class MaxPatternsSlider extends AbstractSliderButton {
        MaxPatternsSlider(int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty(), fractionFromValue(PatternLimitConfig.get()));
            updateMessage();
        }

        private static double fractionFromValue(int value) {
            return (double) (PatternLimitConfig.snap(value) - PatternLimitConfig.MIN)
                    / (double) (PatternLimitConfig.MAX - PatternLimitConfig.MIN);
        }

        private int currentValue() {
            double raw = PatternLimitConfig.MIN
                    + this.value * (double) (PatternLimitConfig.MAX - PatternLimitConfig.MIN);
            return PatternLimitConfig.snap((int) Math.round(raw));
        }

        void syncFromConfig() {
            this.value = fractionFromValue(PatternLimitConfig.get());
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.translatable("patternlimit.slider.value", currentValue()));
        }

        @Override
        protected void applyValue() {
            PatternLimitConfig.set(currentValue());
            scheduleSync();
        }
    }

    private final class HideAboveSlider extends AbstractSliderButton {
        HideAboveSlider(int x, int y, int width, int height) {
            super(x, y, width, height, Component.empty(), fractionFromValue(PatternLimitConfig.getHideAbove()));
            updateMessage();
        }

        private static double fractionFromValue(int value) {
            return (double) PatternLimitConfig.snapHideAbove(value) / (double) PatternLimitConfig.ABSOLUTE_MAX;
        }

        private int currentValue() {
            return PatternLimitConfig.snapHideAbove((int) Math.round(this.value * (double) PatternLimitConfig.ABSOLUTE_MAX));
        }

        @Override
        protected void updateMessage() {
            int value = currentValue();
            setMessage(value <= 0
                    ? Component.translatable("patternlimit.screen.hide_slider.off")
                    : Component.translatable("patternlimit.screen.hide_slider.value", value));
        }

        @Override
        protected void applyValue() {
            PatternLimitConfig.setHideAbove(currentValue());
            scheduleSync();
        }
    }
}
