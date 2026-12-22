package com.trolmastercard.sexmod.entity;

import java.util.Locale;
import org.jspecify.annotations.Nullable;

/**
 * Per-character data. Sizes and attributes come from the 1.12.2 entity classes; animation names
 * must exist in {@code geckolib/animations/entity/<id>.animation.json} (null = none available).
 */
public enum GirlType {
   JENNY(0.49F, 1.95F, 20, "idle", "fastwalk", "run", "sit", true),
   ELLIE(0.6F, 1.8F, 20, "idle", "fastwalk", "run", "sit", true),
   BIA(0.49F, 1.65F, 20, "idle", "fastwalk", "run", "sit", true),
   SLIME(0.6F, 1.8F, 20, "idle", "walk", "run", "sit", true),
   BEE(0.3F, 1.5F, 12, "idle", null, null, null, true),
   LUNA(0.6F, 1.8F, 20, "idle", "fastwalk", "run", "sit", true),
   ALLIE(0.6F, 1.8F, 20, null, null, null, null, true),
   KOBOLD(0.5F, 0.99F, 20, "idle", "walk", "run", "sit", true),
   GOBLIN(0.5F, 1.0F, 20, "idle", "walk", "running", "sit", true),
   GALATH(0.6F, 1.8F, 110, "idle", "walk", "run", "sit", true),
   MANGLELIE(0.6F, 1.8F, 20, "idle", "walk", "running", null, false);

   public final float width;
   public final float height;
   public final double maxHealth;
   public final @Nullable String idle;
   public final @Nullable String walk;
   public final @Nullable String run;
   public final @Nullable String sit;
   public final boolean hasAttackAnimations;

   GirlType(float width, float height, double maxHealth, @Nullable String idle, @Nullable String walk,
         @Nullable String run, @Nullable String sit, boolean hasAttackAnimations) {
      this.width = width;
      this.height = height;
      this.maxHealth = maxHealth;
      this.idle = idle;
      this.walk = walk;
      this.run = run;
      this.sit = sit;
      this.hasAttackAnimations = hasAttackAnimations;
   }

   public String id() {
      return this.name().toLowerCase(Locale.ROOT);
   }

   public String sound(String kind) {
      return "girls." + this.id() + "." + kind;
   }
}
