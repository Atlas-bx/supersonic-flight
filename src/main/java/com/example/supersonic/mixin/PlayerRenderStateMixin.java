package com.example.supersonic.mixin;

import com.example.supersonic.SupermanState;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(PlayerRenderState.class)
public class PlayerRenderStateMixin implements SupermanState {
    @Unique
    private boolean supersonic$superman;

    @Override
    public boolean supersonic$isSuperman() {
        return supersonic$superman;
    }

    @Override
    public void supersonic$setSuperman(boolean value) {
        supersonic$superman = value;
    }
}
