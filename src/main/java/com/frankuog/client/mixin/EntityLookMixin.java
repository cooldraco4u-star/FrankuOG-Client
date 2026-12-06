package com.frankuog.client.mixin;

import com.frankuog.client.module.FreelookModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public class EntityLookMixin {
    /** While freelook is on, mouse movement turns the camera instead of the player. */
    @Inject(method = "changeLookDirection(DD)V", at = @At("HEAD"), cancellable = true, require = 0)
    private void frankuog$freelook(double dx, double dy, CallbackInfo ci) {
        if (FreelookModule.isActive() && (Object) this == MinecraftClient.getInstance().player) {
            FreelookModule.look(dx, dy);
            ci.cancel();
        }
    }
}
