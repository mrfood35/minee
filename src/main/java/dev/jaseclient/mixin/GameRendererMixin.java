package dev.jaseclient.mixin;

import dev.jaseclient.JaseClient;
import dev.jaseclient.JaseConfig;
import dev.jaseclient.StorageEsp;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    @Inject(method = "close", at = @At("RETURN"))
    private void jaseclient$close(CallbackInfo ci) {
        StorageEsp.close();
    }

    /**
     * Custom FOV and zoom. We scale vanilla's result so sprint/speed FOV effects still work.
     */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void jaseclient$fov(Camera camera, float partialTick, boolean useFovSetting,
                                CallbackInfoReturnable<Float> cir) {
        if (!useFovSetting) return;

        float fov = cir.getReturnValue();
        boolean changed = false;

        if (JaseConfig.customFovEnabled) {
            double base = Minecraft.getInstance().options.fov().get();
            if (base > 0) {
                fov = (float) (fov * JaseConfig.customFov / base);
                changed = true;
            }
        }
        if (JaseClient.zooming && JaseConfig.zoomFactor > 0) {
            fov = fov / JaseConfig.zoomFactor;
            changed = true;
        }

        if (changed) {
            cir.setReturnValue(Math.max(1f, Math.min(170f, fov)));
        }
    }
}
