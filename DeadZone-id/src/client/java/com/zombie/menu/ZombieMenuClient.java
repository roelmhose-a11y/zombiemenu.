package com.zombie.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.TitleScreen;

public class ZombieMenuClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ChatStyle.register();
        DeadZoneHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            if (mc.screen instanceof PauseScreen p && p.showsPauseMenu()) {
                mc.setScreen(new ZombiePauseScreen());
            } else if (mc.screen instanceof TitleScreen) {
                mc.setScreen(new DeadZoneTitleScreen());
            }
        });
    }
}
