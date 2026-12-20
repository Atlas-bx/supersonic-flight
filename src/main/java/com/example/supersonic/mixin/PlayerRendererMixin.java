package com.example.supersonic.mixin;

import com.example.supersonic.SupermanState;
import com.example.supersonic.SupersonicClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public class PlayerRendererMixin {
    @Inject(
            method = "extractRenderState(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/client/renderer/entity/state/PlayerRenderState;F)V",
            at = @At("TAIL"))
    private void supersonic$extract(AbstractClientPlayer player, PlayerRenderState state, float partialTick, CallbackInfo ci) {
        boolean mine = player == Minecraft.getInstance().player;
        ((SupermanState) state).supersonic$setSuperman(mine && SupersonicClient.poseActive);
    }
}
