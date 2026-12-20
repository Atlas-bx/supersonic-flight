package com.example.supersonic;

/** Duck interface added to PlayerRenderState so the model knows when to strike the pose. */
public interface SupermanState {
    boolean supersonic$isSuperman();

    void supersonic$setSuperman(boolean value);
}
