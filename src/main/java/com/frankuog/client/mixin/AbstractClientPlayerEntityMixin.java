package com.frankuog.client.mixin;

import com.frankuog.client.FrankuOGClient;
import com.frankuog.client.cape.CapeManager;
import com.frankuog.client.cape.CapeNet;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.AssetInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractClientPlayerEntity.class)
public abstract class AbstractClientPlayerEntityMixin {
    private static boolean frankuog$logged;

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true, require = 0)
    private void frankuog$cape(CallbackInfoReturnable<SkinTextures> cir) {
        AbstractClientPlayerEntity self = (AbstractClientPlayerEntity) (Object) this;
        String id = CapeNet.capeFor(self.getUuid(), MinecraftClient.getInstance());
        SkinTextures s = cir.getReturnValue();
        if (id.isEmpty() || s == null) return;
        AssetInfo.TextureAssetInfo asset = CapeManager.asset(id);
        if (asset == null) return;
        cir.setReturnValue(new SkinTextures(s.body(), asset, asset, s.model(), s.secure()));
        if (!frankuog$logged) { frankuog$logged = true; FrankuOGClient.LOGGER.info("FrankuOG cape hook (skin) is active"); }
    }
}
