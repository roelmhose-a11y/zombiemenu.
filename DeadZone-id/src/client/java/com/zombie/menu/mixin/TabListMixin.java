package com.zombie.menu.mixin;

import com.zombie.menu.PlayerIds;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerTabOverlay.class)
public class TabListMixin {
    @Inject(method = "getNameForDisplay", at = @At("HEAD"), cancellable = true)
    private void zombiemenu$idName(PlayerInfo info, CallbackInfoReturnable<Component> cir) {
        cir.setReturnValue(PlayerIds.label(info.getProfile().id()));
    }
}
