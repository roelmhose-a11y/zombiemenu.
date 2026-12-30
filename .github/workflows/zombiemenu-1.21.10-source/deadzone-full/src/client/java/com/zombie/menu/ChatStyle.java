package com.zombie.menu;

import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class ChatStyle {
    private static final ResourceLocation HAND =
            ResourceLocation.fromNamespaceAndPath("zombiemenu", "textures/gui/hand.png");
    private static final int RED = 0xFFC3141B, DARK_RED = 0xFF4A070A;

    public static void register() {
        ScreenEvents.AFTER_INIT.register((mc, screen, width, height) -> {
            if (!(screen instanceof ChatScreen chatScreen)) return;
            EditBox box = null;
            for (var child : screen.children()) {
                if (child instanceof EditBox e) box = e;
            }
            if (box == null) return;
            EditBox input = box;
            input.setX(22);
            input.setWidth(width - 46);
            input.setHint(Component.literal("§8Type a message..."));

            ScreenEvents.afterRender(screen).register((s, g, mouseX, mouseY, delta) -> {
                ChatComponent chat = mc.gui.getChat();
                int right = Math.min(width - 2, chat.getWidth() + 14);
                int bottom = height - 38;
                int top = Math.max(2, bottom - chat.getHeight() - 4);
                border(g, 0, top, right, bottom);
                g.fill(0, top, 2, bottom, RED);

                border(g, 1, height - 16, 18, height - 1);
                g.blit(RenderPipelines.GUI_TEXTURED, HAND, 3, height - 15, 0, 0, 13, 13, 13, 13);
                border(g, 19, height - 16, width - 19, height - 1);

                boolean hover = mouseX >= width - 17 && mouseY >= height - 16;
                g.fill(width - 17, height - 16, width - 1, height - 1, hover ? RED : 0xFF3A3A3A);
                g.drawCenteredString(mc.font, ">", width - 9, height - 12, 0xFFFFFFFF);
            });

            ScreenMouseEvents.allowMouseClick(screen).register((s, event) -> {
                if (event.button() == 0 && event.x() >= width - 17 && event.y() >= height - 16) {
                    chatScreen.handleChatInput(input.getValue(), true);
                    mc.setScreen(null);
                    return false;
                }
                return true;
            });
        });
    }

    // Red outline with a darker glow inside, leaving the middle see-through
    private static void border(GuiGraphics g, int x1, int y1, int x2, int y2) {
        outline(g, x1, y1, x2, y2, RED);
        outline(g, x1 + 1, y1 + 1, x2 - 1, y2 - 1, DARK_RED);
    }

    private static void outline(GuiGraphics g, int x1, int y1, int x2, int y2, int color) {
        g.fill(x1, y1, x2, y1 + 1, color);
        g.fill(x1, y2 - 1, x2, y2, color);
        g.fill(x1, y1 + 1, x1 + 1, y2 - 1, color);
        g.fill(x2 - 1, y1 + 1, x2, y2 - 1, color);
    }
}
