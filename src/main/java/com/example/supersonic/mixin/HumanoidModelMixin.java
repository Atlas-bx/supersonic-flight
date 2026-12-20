package com.example.supersonic.mixin;

import com.example.supersonic.SupermanState;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin {
    @Shadow @Final public ModelPart head;
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart rightLeg;
    @Shadow @Final public ModelPart leftLeg;

    @Inject(
            method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V",
            at = @At("TAIL"))
    private void supersonic$superman(HumanoidRenderState state, CallbackInfo ci) {
        if (!(state instanceof SupermanState s) || !s.supersonic$isSuperman()) return;

        ModelPart root = ((Model) (Object) this).root();

        // Lay the whole body flat along the look direction, centred on the hitbox.
        root.xRot = Mth.HALF_PI + state.xRot * Mth.DEG_TO_RAD;
        root.yRot = state.yRot * Mth.DEG_TO_RAD;
        root.y += 12.0f;
        root.z -= 12.0f;

        // Head looks straight ahead (cancels the body's 90 degree tilt).
        head.xRot = -Mth.HALF_PI;
        head.yRot = 0;
        head.zRot = 0;

        // One fist forward, one at the hip.
        rightArm.xRot = Mth.PI;
        rightArm.yRot = 0;
        rightArm.zRot = 0;
        leftArm.xRot = 0.1f;
        leftArm.yRot = 0;
        leftArm.zRot = 0;

        // Legs together, trailing.
        rightLeg.xRot = 0.05f;
        rightLeg.yRot = 0;
        rightLeg.zRot = 0.04f;
        leftLeg.xRot = 0.12f;
        leftLeg.yRot = 0;
        leftLeg.zRot = -0.04f;
    }
}
