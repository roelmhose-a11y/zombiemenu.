package com.zombie.menu.mixin;

import com.zombie.menu.PlayerIds;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderer.class)
public class NameTagMixin {
    @Inject(method = "getNameTag", at = @At("HEAD"), cancellable = true)
    private void zombiemenu$idTag(Entity entity, CallbackInfoReturnable<Component> cir) {
        if (entity instanceof Player) cir.setReturnValue(PlayerIds.label(entity.getUUID()));
    }
}
