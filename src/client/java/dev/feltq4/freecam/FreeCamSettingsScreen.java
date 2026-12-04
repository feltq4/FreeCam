package dev.feltq4.freecam;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class FreeCamSettingsScreen extends Screen {
    public FreeCamSettingsScreen() {
        super(Component.literal("FreeCam Settings"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int top = this.height / 2 - 45;

        this.addRenderableWidget(Button.builder(speedText(), button -> {
            FreeCamSettings.changeSpeed(0.1);
            button.setMessage(speedText());
        }).bounds(center - 100, top, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Speed - 0.1"), button -> {
            FreeCamSettings.changeSpeed(-0.1);
            button.setMessage(speedText());
        }).bounds(center - 100, top + 25, 98, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Speed + 0.1"), button -> {
            FreeCamSettings.changeSpeed(0.1);
            button.setMessage(speedText());
        }).bounds(center + 2, top + 25, 98, 20).build());

        this.addRenderableWidget(Button.builder(modeText(), button -> {
            FreeCamSettings.cycleMode();
            button.setMessage(modeText());
        }).bounds(center - 100, top + 55, 200, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
                .bounds(center - 100, top + 85, 200, 20).build());
    }

    private static Component speedText() {
        return Component.literal(String.format(java.util.Locale.ROOT, "Flight speed: %.1f", FreeCamSettings.speed));
    }

    private static Component modeText() {
        return Component.literal("Flight type: " + FreeCamSettings.modeLabel());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 70, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
