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
    private static final int W = 150;

    // 9x9 pixel icons
    private static final String[] HEART = {
        ".........", ".##...##.", "####.####", "#########", "#########", ".#######.", "..#####..", "...###...", "....#...."};
    private static final String[] SHIELD = {
        "#########", "#########", "#########", "#########", "#########", ".#######.", "..#####..", "...###...", "....#...."};
    private static final String[] FOOD = {
        "#.#.#..##", "#.#.#.###", "#.#.#.###", "#####.###", ".###..###", "..#....##", "..#....##", "..#....##", "..#....##"};
    private static final String[] LUNGS = {
        "....#....", "....#....", "..##.##..", ".###.###.", "####.####", "####.####", "####.####", "###...###", ".#.....#."};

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

        box(g, mc, x, 72, 73, 0xFF3FA34D, "$ " + score(mc, player, "money"));
        box(g, mc, x + 77, 72, 73, 0xFFF7931A, "BTC " + score(mc, player, "bitcoin"));
        box(g, mc, x, 87, 73, 0xFF3FA34D, "Players: " + mc.getConnection().getOnlinePlayers().size());
        box(g, mc, x + 77, 87, 73, 0xFF3B82F6, "ID: " + player.getId());
        box(g, mc, x, 102, W, 0xFFE8353B, "Postal: " + player.getBlockX() + ", " + player.getBlockZ());

        float health = player.getHealth() / player.getMaxHealth();
        float armor = player.getArmorValue() / 20f;
        float food = player.getFoodData().getFoodLevel() / 20f;
        float air = player.getAirSupply() / (float) player.getMaxAirSupply();

        ring(g, mc, x + 30, 130, health, 0xFFE8353B, HEART);
        ring(g, mc, x + 60, 130, armor, 0xFFB8C0CC, SHIELD);
        ring(g, mc, x + 90, 130, food, 0xFFE0A030, FOOD);
        ring(g, mc, x + 120, 130, air, 0xFF38BDF8, LUNGS);
    }

    // Reads a value that the server keeps in a scoreboard objective
    private static int score(Minecraft mc, LocalPlayer player, String name) {
        Scoreboard board = mc.level.getScoreboard();
        Objective objective = board.getObjective(name);
        if (objective == null) return 0;
        ReadOnlyScoreInfo info = board.getPlayerScoreInfo(player, objective);
        return info == null ? 0 : info.value();
    }

    private static void box(GuiGraphics g, Minecraft mc, int x, int y, int width, int color, String text) {
        g.fill(x, y, x + width, y + 13, 0xB0101014);
        g.fill(x, y, x + 2, y + 13, color);
        g.drawString(mc.font, text, x + 5, y + 3, 0xFFFFFFFF);
    }

    private static void ring(GuiGraphics g, Minecraft mc, int cx, int cy, float value, int color, String[] icon) {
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
        for (int row = 0; row < icon.length; row++) {
            for (int col = 0; col < icon[row].length(); col++) {
                if (icon[row].charAt(col) == '#') {
                    g.fill(cx - 4 + col, cy - 4 + row, cx - 3 + col, cy - 3 + row, color);
                }
            }
        }
        g.drawCenteredString(mc.font, Math.round(value * 100) + "%", cx, cy + 15, 0xFFFFFFFF);
    }
}
