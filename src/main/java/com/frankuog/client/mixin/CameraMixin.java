package com.frankuog.client.mixin;

import com.frankuog.client.module.FreelookModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow protected abstract void setRotation(float yaw, float pitch);

    /** Make the camera orbit using the freelook angles (third person). */
    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getYaw(F)F"), require = 0)
    private float frankuog$yaw(Entity e, float tickProgress) {
        if (FreelookModule.isActive() && e == MinecraftClient.getInstance().player) return FreelookModule.yaw();
        return e.getYaw(tickProgress);
    }

    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;getPitch(F)F"), require = 0)
    private float frankuog$pitch(Entity e, float tickProgress) {
        if (FreelookModule.isActive() && e == MinecraftClient.getInstance().player) return FreelookModule.pitch();
        return e.getPitch(tickProgress);
    }

    /** First person: just set the rotation at the end. */
    @Inject(method = "update", at = @At("TAIL"), require = 0)
    private void frankuog$freelook(World world, Entity entity, boolean thirdPerson, boolean inverse, float tickProgress, CallbackInfo ci) {
        if (FreelookModule.isActive() && entity == MinecraftClient.getInstance().player) {
            setRotation(FreelookModule.yaw(), FreelookModule.pitch());
        }
    }
}
