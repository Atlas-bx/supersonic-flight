package com.example.supersonic;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import java.util.Locale;

public class SupersonicClient implements ClientModInitializer {

    // ---- Tweak these -------------------------------------------------------
    /** Speeds are in blocks per tick (20 ticks = 1 second). */
    public static final double SOUND_BARRIER = 3.0;   // 60 blocks/s = "Mach 1" in game scale
    public static final double LIGHT_SPEED = 9.5;     // 190 blocks/s = cap (see README)
    private static final double START_SPEED = 0.8;
    private static final double MIN_ACTIVE = 0.6;
    private static final double GROWTH = 1.015;        // multiplicative gain per tick while holding Shift
    private static final double ADD = 0.01;            // flat gain per tick
    private static final double COAST_DECAY = 0.93;    // slow-down after releasing Shift
    // ------------------------------------------------------------------------

    public static double speed = 0;
    public static boolean boosting = false;
    public static boolean poseActive = false;

    private static double prevSpeed = 0;
    private static boolean wasAtLight = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(SupersonicClient::tick);
        HudRenderCallback.EVENT.register(SupersonicClient::renderHud);
    }

    private static void reset() {
        speed = 0;
        prevSpeed = 0;
        boosting = false;
        poseActive = false;
        wasAtLight = false;
    }

    private static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        ClientLevel level = mc.level;
        if (p == null || level == null) {
            reset();
            return;
        }
        if (mc.isPaused()) return;

        boolean flying = p.getAbilities().flying || p.isFallFlying();
        boosting = flying && mc.screen == null && mc.options.keyShift.isDown();

        prevSpeed = speed;
        if (boosting) {
            if (speed < START_SPEED) speed = Math.max(START_SPEED, p.getDeltaMovement().length());
            speed = Math.min(LIGHT_SPEED, speed * GROWTH + ADD);
        } else if (flying && speed > MIN_ACTIVE) {
            speed *= COAST_DECAY;
        } else {
            speed = 0;
        }

        if (speed < MIN_ACTIVE) {
            speed = 0;
            poseActive = false;
            wasAtLight = false;
            return;
        }
        poseActive = true;

        Vec3 look = p.getLookAngle();
        p.setDeltaMovement(look.scale(speed));

        double ratio = speed / LIGHT_SPEED;
        Vec3 center = p.position().add(0, p.getBbHeight() * 0.5, 0);
        RandomSource rnd = p.getRandom();

        // Wind rushing past
        int streaks = 3 + (int) (ratio * 10);
        for (int i = 0; i < streaks; i++) {
            Vec3 off = new Vec3(rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()).scale(1.6);
            Vec3 at = center.add(look.scale(4 + rnd.nextDouble() * 6)).add(off);
            Vec3 vel = look.scale(-speed * 0.9);
            level.addParticle(ParticleTypes.CLOUD, at.x, at.y, at.z, vel.x, vel.y, vel.z);
        }

        // Shock cone behind you once supersonic
        if (speed >= SOUND_BARRIER && level.getGameTime() % 2 == 0) {
            ring(level, center.subtract(look.scale(1.5)), look, 1.0, 14, ParticleTypes.CLOUD, 0.25, speed * 0.2);
        }

        // Light streaks near the cap
        if (ratio > 0.9) {
            for (int i = 0; i < 5; i++) {
                Vec3 off = new Vec3(rnd.nextGaussian(), rnd.nextGaussian(), rnd.nextGaussian()).scale(1.2);
                Vec3 at = center.add(look.scale(3 + rnd.nextDouble() * 5)).add(off);
                Vec3 vel = look.scale(-speed * 0.5);
                level.addParticle(ParticleTypes.END_ROD, at.x, at.y, at.z, vel.x, vel.y, vel.z);
            }
        }

        // Wind sound, higher pitch the faster you go
        if (level.getGameTime() % 5 == 0) {
            level.playLocalSound(center.x, center.y, center.z, SoundEvents.WIND_CHARGE_THROW,
                    SoundSource.PLAYERS, 0.7f, (float) (0.5 + ratio), false);
        }

        // Sonic boom
        if (prevSpeed < SOUND_BARRIER && speed >= SOUND_BARRIER) {
            Vec3 front = center.add(look.scale(2));
            level.addParticle(ParticleTypes.SONIC_BOOM, front.x, front.y, front.z, 0, 0, 0);
            ring(level, center.add(look.scale(1.0)), look, 1.5, 48, ParticleTypes.CLOUD, 0.9, 0.0);
            level.playLocalSound(center.x, center.y, center.z, SoundEvents.WARDEN_SONIC_BOOM,
                    SoundSource.PLAYERS, 3.0f, 1.0f, false);
            level.playLocalSound(center.x, center.y, center.z, SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.PLAYERS, 3.0f, 0.6f, false);
        }

        // Light-speed flash
        boolean atLight = speed >= LIGHT_SPEED - 1e-6;
        if (atLight && !wasAtLight) {
            ring(level, center.add(look.scale(1.5)), look, 1.5, 64, ParticleTypes.END_ROD, 1.2, 0.0);
            level.addParticle(ParticleTypes.FLASH, center.x, center.y, center.z, 0, 0, 0);
            level.playLocalSound(center.x, center.y, center.z, SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 3.0f, 1.5f, false);
        }
        wasAtLight = atLight;

        // Camera shake
        if (ratio > 0.4) {
            float amp = (float) ((ratio - 0.4) * 1.5);
            p.setYRot(p.getYRot() + (float) (rnd.nextDouble() - 0.5) * amp);
            p.setXRot(Mth.clamp(p.getXRot() + (float) (rnd.nextDouble() - 0.5) * amp, -90f, 90f));
        }
    }

    /** A ring of particles in the plane perpendicular to {@code look}. */
    private static void ring(ClientLevel level, Vec3 c, Vec3 look, double radius, int count,
                             ParticleOptions type, double outSpeed, double backSpeed) {
        Vec3 right = look.cross(new Vec3(0, 1, 0));
        if (right.lengthSqr() < 1e-4) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = right.cross(look).normalize();
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2 * i / count;
            Vec3 dir = right.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            level.addParticle(type,
                    c.x + dir.x * radius, c.y + dir.y * radius, c.z + dir.z * radius,
                    dir.x * outSpeed - look.x * backSpeed,
                    dir.y * outSpeed - look.y * backSpeed,
                    dir.z * outSpeed - look.z * backSpeed);
        }
    }

    private static void renderHud(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || speed < MIN_ACTIVE) return;

        int w = g.guiWidth();
        int h = g.guiHeight();
        double ratio = speed / LIGHT_SPEED;

        // White-out as you approach light speed
        if (ratio > 0.8) {
            int alpha = (int) (Mth.clamp((ratio - 0.8) / 0.2, 0, 1) * 0.35 * 255);
            g.fill(0, 0, w, h, (alpha << 24) | 0xFFFFFF);
        }

        String text;
        int color;
        if (speed >= LIGHT_SPEED - 1e-3) {
            text = "LIGHT SPEED";
            color = 0xFFFFFF55;
        } else if (speed >= SOUND_BARRIER) {
            text = String.format(Locale.ROOT, "MACH %.1f  |  %.0f%% c", speed / SOUND_BARRIER, ratio * 100);
            color = 0xFF55FFFF;
        } else {
            text = String.format(Locale.ROOT, "MACH %.2f", speed / SOUND_BARRIER);
            color = 0xFFFFFFFF;
        }
        g.drawCenteredString(mc.font, text, w / 2, h - 70, color);
    }
}
