package com.zombie.menu;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.Scoreboard;

public final class DeadZoneHud {
    private static final ResourceLocation LOGO =
            ResourceLocation.fromNamespaceAndPath("zombiemenu", "textures/gui/deadzone.png");
    private static final int W = 164;

    // Icons: white 32x32 textures, tinted in code
    private static final ResourceLocation MONEY_ICON = icon("money");
    private static final ResourceLocation BITCOIN_ICON = icon("bitcoin");
    private static final ResourceLocation PLAYERS_ICON = icon("players");
    private static final ResourceLocation POSTAL_ICON = icon("postal");
    private static final ResourceLocation ID_ICON = icon("id");
    private static final ResourceLocation HEALTH_ICON = icon("health");
    private static final ResourceLocation ARMOR_ICON = icon("armor");
    private static final ResourceLocation FOOD_ICON = icon("food");
    private static final ResourceLocation AIR_ICON = icon("air");

    private static ResourceLocation icon(String name) {
        return ResourceLocation.fromNamespaceAndPath("zombiemenu", "textures/gui/hud/" + name + ".png");
    }

    public static void register() {
        HudElementRegistry.removeElement(VanillaHudElements.HEALTH_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.ARMOR_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.FOOD_BAR);
        HudElementRegistry.removeElement(VanillaHudElements.AIR_BAR);
        HudElementRegistry.addLast(ResourceLocation.fromNamespaceAndPath("zombiemenu", "hud"),
                (g, tick) -> render(g));
    }

    private static void render(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.options.hideGui || mc.getConnection() == null) return;

        int x = g.guiWidth() - W - 4;
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, x + (W - 56) / 2, 2, 0, 0, 56, 56, 56, 56);
        g.drawCenteredString(mc.font, "Welcome to DEADZONE", x + W / 2, 60, 0xFFE8353B);

        box(g, mc, x, 72, 80, 0xFF65A30D, MONEY_ICON, "$" + score(mc, player, "money"));
        box(g, mc, x + 84, 72, 80, 0xFF14B8A6, BITCOIN_ICON, String.valueOf(score(mc, player, "bitcoin")));
        box(g, mc, x, 87, 80, 0xFF4D9F2F, PLAYERS_ICON, "Players: " + mc.getConnection().getOnlinePlayers().size());
        box(g, mc, x + 84, 87, 80, 0xFFD99A1B, ID_ICON, "ID: " + PlayerIds.of(player.getUUID()));
        box(g, mc, x, 102, W, 0xFFE8641B, POSTAL_ICON, "Postal: " + player.getBlockX() + ", " + player.getBlockZ());

        float health = player.getHealth() / player.getMaxHealth();
        float armor = player.getArmorValue() / 20f;
        float food = player.getFoodData().getFoodLevel() / 20f;
        float air = player.getAirSupply() / (float) player.getMaxAirSupply();

        ring(g, mc, x + 37, 130, health, 0xFFE83E6B, HEALTH_ICON);
        ring(g, mc, x + 67, 130, armor, 0xFFB8C0CC, ARMOR_ICON);
        ring(g, mc, x + 97, 130, food, 0xFFF59E0B, FOOD_ICON);
        ring(g, mc, x + 127, 130, air, 0xFF38BDF8, AIR_ICON);
    }

    // Reads a value that the server keeps in a scoreboard objective
    private static int score(Minecraft mc, LocalPlayer player, String name) {
        Scoreboard board = mc.level.getScoreboard();
        Objective objective = board.getObjective(name);
        if (objective == null) return 0;
        ReadOnlyScoreInfo info = board.getPlayerScoreInfo(player, objective);
        return info == null ? 0 : info.value();
    }

    private static void box(GuiGraphics g, Minecraft mc, int x, int y, int width, int color,
                            ResourceLocation icon, String text) {
        g.fill(x, y, x + width, y + 13, 0xB0101014);
        // coloured square with slightly rounded corners, white icon inside
        g.fill(x + 2, y + 1, x + 12, y + 12, color);
        g.fill(x + 1, y + 2, x + 13, y + 11, color);
        drawIcon(g, icon, x + 3, y + 2, 9, 0xFFFFFFFF);
        g.drawString(mc.font, text, x + 15, y + 3, 0xFFFFFFFF);
    }

    private static void drawIcon(GuiGraphics g, ResourceLocation icon, int x, int y, int size, int color) {
        g.blit(RenderPipelines.GUI_TEXTURED, icon, x, y, 0, 0, size, size, 32, 32, 32, 32, color);
    }

    private static void ring(GuiGraphics g, Minecraft mc, int cx, int cy, float value, int color, ResourceLocation icon) {
        value = Mth.clamp(value, 0f, 1f);
        for (int dy = -12; dy <= 12; dy++) {
            for (int dx = -12; dx <= 12; dx++) {
                double d = Math.sqrt(dx * dx + dy * dy);
                if (d > 12.3) continue;
                double turn = (Math.atan2(dx, -dy) / (Math.PI * 2) + 1) % 1;
                int c = d < 9.6 ? 0xC0101014 : (turn < value || value >= 1f ? color : 0xFF33333A);
                g.fill(cx + dx, cy + dy, cx + dx + 1, cy + dy + 1, c);
            }
        }
        drawIcon(g, icon, cx - 5, cy - 5, 11, color);
        g.drawCenteredString(mc.font, Math.round(value * 100) + "%", cx, cy + 15, 0xFFFFFFFF);
    }
}
