package com.example.supersonic.mixin;

import com.example.supersonic.SupersonicClient;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    /** Widen the FOV as you speed up for that tunnel-vision rush. */
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void supersonic$fov(Camera camera, float partialTick, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
        double ratio = SupersonicClient.speed / SupersonicClient.LIGHT_SPEED;
        if (ratio > 0.1) {
            cir.setReturnValue(Math.min(160.0f, cir.getReturnValue() + (float) (ratio * 45.0)));
        }
    }
}
