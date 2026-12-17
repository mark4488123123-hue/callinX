package com.example.killaura;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class AuraGuiScreen extends Screen {
    private static final int PANEL_W = 248;
    private static final int PANEL_H = 198;

    private int left;
    private int top;

    public AuraGuiScreen() {
        super(Text.literal("KillAura Client"));
    }

    @Override
    protected void init() {
        this.left = (this.width - PANEL_W) / 2;
        this.top = (this.height - PANEL_H) / 2;

        int x = this.left + 16;
        int w = PANEL_W - 32;

        this.addDrawableChild(ButtonWidget.builder(toggleText(), btn -> {
            AuraConfig.enabled = !AuraConfig.enabled;
            btn.setMessage(toggleText());
        }).dimensions(x, this.top + 48, w, 22).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("-"), btn -> {
            AuraConfig.range = Math.max(2.0, Math.round((AuraConfig.range - 0.5) * 10.0) / 10.0);
        }).dimensions(x, this.top + 82, 32, 20).build());

        this.addDrawableChild(ButtonWidget.builder(Text.literal("+"), btn -> {
            AuraConfig.range = Math.min(6.0, Math.round((AuraConfig.range + 0.5) * 10.0) / 10.0);
        }).dimensions(x + w - 32, this.top + 82, 32, 20).build());

        this.addDrawableChild(ButtonWidget.builder(hostileText(), btn -> {
            AuraConfig.onlyHostile = !AuraConfig.onlyHostile;
            btn.setMessage(hostileText());
        }).dimensions(x, this.top + 114, w, 20).build());

        this.addDrawableChild(ButtonWidget.builder(swingText(), btn -> {
            AuraConfig.swingHand = !AuraConfig.swingHand;
            btn.setMessage(swingText());
        }).dimensions(x, this.top + 142, w, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x88070912);

        context.fill(this.left - 2, this.top - 2, this.left + PANEL_W + 2, this.top + PANEL_H + 2, 0x557C4DFF);
        context.fill(this.left, this.top, this.left + PANEL_W, this.top + PANEL_H, 0xF011131F);

        context.fillGradient(this.left, this.top, this.left + PANEL_W, this.top + 3, 0xFF7C4DFF, 0xFF00E5FF);

        context.drawTextWithShadow(this.textRenderer, "AURA // 1.21.11", this.left + 16, this.top + 16, 0xFFFFFFFF);
        int dotColor = AuraConfig.enabled ? 0xFF2EE59D : 0xFFFF5C7A;
        context.fill(this.left + PANEL_W - 26, this.top + 16, this.left + PANEL_W - 16, this.top + 26, dotColor);

        context.fill(this.left + 16, this.top + 36, this.left + PANEL_W - 16, this.top + 37, 0x33FFFFFF);

        int barX = this.left + 56;
        int barY = this.top + 88;
        int barW = PANEL_W - 112;
        double progress = (AuraConfig.range - 2.0) / 4.0;
        int fillW = (int) Math.round(barW * progress);

        context.fill(barX, barY, barX + barW, barY + 8, 0xFF1F2438);
        context.fillGradient(barX, barY, barX + fillW, barY + 8, 0xFF7C4DFF, 0xFF00E5FF);
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "Дистанция: " + AuraConfig.range,
                this.left + PANEL_W / 2,
                this.top + 72,
                0xFFD4D8F0
        );

        context.drawCenteredTextWithShadow(
                this.textRenderer,
                "RShift — меню  |  R — вкл/выкл",
                this.left + PANEL_W / 2,
                this.top + PANEL_H - 18,
                0xFF8B92B2
        );

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    private Text toggleText() {
        return Text.literal("KillAura: " + (AuraConfig.enabled ? "ВКЛ" : "ВЫКЛ"));
    }

    private Text hostileText() {
        return Text.literal("Цели: " + (AuraConfig.onlyHostile ? "Только враждебные" : "Все живые"));
    }

    private Text swingText() {
        return Text.literal("Взмах рукой: " + (AuraConfig.swingHand ? "Да" : "Нет"));
    }
}
