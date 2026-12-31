package com.zombie.menu;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DeadZoneTitleScreen extends Screen {
    private static final ResourceLocation LOGO =
            ResourceLocation.fromNamespaceAndPath("zombiemenu", "textures/gui/deadzone.png");

    public DeadZoneTitleScreen() {
        super(Component.literal("DEADZONE"));
    }

    private static String serverAddress() {
        try (InputStream in = DeadZoneTitleScreen.class.getResourceAsStream("/server.txt")) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8).trim();
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height - 112;
        addRenderableWidget(Button.builder(Component.literal("§c§lCONNECT SERVER"), b -> connect())
                .bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("SETTINGS"),
                b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)))
                .bounds(x, y + 48, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("QUIT GAME"), b -> minecraft.stop())
                .bounds(x, y + 72, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("SINGLEPLAYER"),
                b -> minecraft.setScreen(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(this)))
                .bounds(x, y + 24, 200, 20).build());
    }

    private void connect() {
        String address = serverAddress();
        ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(address),
                new ServerData("DEADZONE", address, ServerData.Type.OTHER), false, null);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fillGradient(0, 0, width, height, 0xFF000000, 0xFF2A0508);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int size = Math.max(64, Math.min(height - 124, width - 20));
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, (width - size) / 2, (height - 116 - size) / 2,
                0, 0, size, size, size, size);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
