package com.frankuog.client.mixin;

import com.frankuog.client.module.WorldFeelModules;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {
    @Shadow @Final private Random random;

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void frankuog$flat(ItemEntityRenderState state, MatrixStack matrices,
                               OrderedRenderCommandQueue queue, CameraRenderState camera, CallbackInfo ci) {
        if (!WorldFeelModules.DroppedItemPhysics.active()) return;
        matrices.push();
        matrices.translate(0.0, 0.03, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotation(state.uniqueOffset * 6.2831855f));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90.0f));
        ItemEntityRenderer.render(matrices, queue, state.light, state, this.random);
        matrices.pop();
        ci.cancel();
    }
}
