package com.flugel;

import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

/** Unbreakable (0 durability = not damageable), strong, enchantable. */
public class ScytheTier implements Tier {
    public static final ScytheTier INSTANCE = new ScytheTier();

    @Override public int getUses() { return 0; }
    @Override public float getSpeed() { return 1.0f; }
    @Override public float getAttackDamageBonus() { return 5.0f; }
    @Override public int getLevel() { return 0; }
    @Override public int getEnchantmentValue() { return 25; }
    @Override public Ingredient getRepairIngredient() { return Ingredient.EMPTY; }
}
