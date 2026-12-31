package com.zombie.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.lwjgl.glfw.GLFW;

public class ZombiePauseScreen extends Screen {
    // Buttons, in the coordinates of the 1672x941 concept image
    private static final String[] NAMES = {"resume", "settings", "mainmenu", "quit"};
    private static final int[][] ART = {{150,458,330,54}, {150,527,270,52}, {150,590,300,52}, {150,653,370,54}};
    private static final int[][] HIT = {{134,454,506,62}, {134,521,506,60}, {134,584,506,60}, {134,647,506,62}};
    private int selected = 0;

    public ZombiePauseScreen() {
        super(Component.literal("Game Paused"));
    }

    private float scale() {
        return Math.min(width / 1672f, height / 941f);
    }

    private int buttonAt(double mouseX, double mouseY) {
        double x = mouseX / scale(), y = mouseY / scale();
        for (int i = 0; i < HIT.length; i++) {
            int[] h = HIT[i];
            if (x >= h[0] && x < h[0] + h[2] && y >= h[1] && y < h[1] + h[3]) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // The live game stays visible, darkened
        g.fill(0, 0, width, height, 0x88100808);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        float s = scale();
        int w = Math.round(width / s), h = Math.round(height / s);
        g.pose().pushMatrix();
        g.pose().scale(s, s);

        g.fill(80, 40, 690, 735, 0xD0080606);
        draw(g, "logo", 135, 55, 620, 277);

        g.fill(100, 350, 590, 432, 0xFF5E0C10);
        draw(g, "paused", 95, 343, 500, 94);

        for (int i = 0; i < NAMES.length; i++) {
            if (i == selected) {
                int[] r = HIT[i];
                g.fill(r[0], r[1], r[0] + r[2], r[1] + r[3], 0xFFE0282E);
                g.fill(r[0] + 3, r[1] + 3, r[0] + r[2] - 3, r[1] + r[3] - 3, 0xFF6E0E12);
            }
            int[] a = ART[i];
            draw(g, NAMES[i], a[0], a[1], a[2], a[3]);
        }

        // Anchored to the screen edges, so other aspect ratios still look right
        g.fill(72, h - 154, 635, h - 76, 0xC0101010);
        draw(g, "hint", 95, h - 141, 465, 52);
        g.fill(w - 415, 28, w - 55, 95, 0xC05E0C10);
        draw(g, "surviving", w - 447, 20, 400, 85);
        draw(g, "esc", w - 217, h - 96, 135, 45);

        g.pose().popMatrix();
    }

    private void draw(GuiGraphics g, String name, int x, int y, int w, int h) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("zombiemenu", "textures/gui/" + name + ".png");
        g.blit(RenderPipelines.GUI_TEXTURED, id, x, y, 0, 0, w, h, w, h);
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        int i = buttonAt(mouseX, mouseY);
        if (i >= 0) selected = i;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int i = buttonAt(event.x(), event.y());
        if (event.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && i >= 0) {
            press(i);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (key == GLFW.GLFW_KEY_UP) { selected = (selected + 3) % 4; return true; }
        if (key == GLFW.GLFW_KEY_DOWN) { selected = (selected + 1) % 4; return true; }
        if (key == GLFW.GLFW_KEY_ENTER) { press(selected); return true; }
        return super.keyPressed(event); // ESC closes the menu
    }

    private void press(int i) {
        minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0f));
        switch (i) {
            case 0 -> onClose();
            case 1 -> minecraft.setScreen(new OptionsScreen(this, minecraft.options));
            case 2 -> {
                if (minecraft.level != null) minecraft.level.disconnect(ClientLevel.DEFAULT_QUIT_MESSAGE);
                minecraft.disconnectWithProgressScreen();
                minecraft.setScreen(new net.minecraft.client.gui.screens.TitleScreen());
            }
            case 3 -> minecraft.stop();
        }
    }
}
