package com.flugel;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Invisible marker effect. The Flugel origin keeps it on you so clients know to draw wings and a halo. */
public class WingedEffect extends MobEffect {
    public WingedEffect() {
        super(MobEffectCategory.NEUTRAL, 0xFFE9A0);
    }
}
