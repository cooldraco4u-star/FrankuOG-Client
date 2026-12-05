package com.frankuog.client.mixin;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.cape.CapeNet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerEntityRenderer.class)
public class PlayerEntityRendererMixin {
    private static boolean frankuog$logged;

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V",
            at = @At("RETURN"), require = 0)
    private void frankuog$cape(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickProgress, CallbackInfo ci) {
        String id = CapeNet.capeFor(entity.getUuid(), MinecraftClient.getInstance());
        if (id.isEmpty() || state.skinTextures == null) return;
        AssetInfo.TextureAssetInfo asset = CapeManager.asset(id);
        if (asset == null) return;
        SkinTextures s = state.skinTextures;
        state.skinTextures = new SkinTextures(s.body(), asset, asset, s.model(), s.secure());
        state.capeVisible = true;
        if (!frankuog$logged) { frankuog$logged = true; FrankuOGClient.LOGGER.info("FrankuOG cape hook (renderer) is active"); }
    }
}
