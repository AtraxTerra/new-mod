package com.trolmastercard.sexmod.entity;

import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import com.geckolib.animation.object.PlayState;
import com.geckolib.util.GeckoLibUtil;
import com.trolmastercard.sexmod.registry.ModSounds;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.OwnerHurtTargetGoal;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Companion NPC. The vanilla owner plays the role of the 1.12.2 "master": right-click to make her
 * follow, right-click again to make her wait, sneak + right-click to dismiss her.
 */
public class GirlEntity extends TamableAnimal implements GeoEntity {
   private static final int HEAL_INTERVAL = 80;

   public final GirlType girlType;
   private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

   public GirlEntity(EntityType<? extends GirlEntity> type, Level level, GirlType girlType) {
      super(type, level);
      this.girlType = girlType;
   }

   public static AttributeSupplier.Builder createAttributes(GirlType type) {
      return Animal.createAnimalAttributes()
         .add(Attributes.MAX_HEALTH, type.maxHealth)
         .add(Attributes.MOVEMENT_SPEED, 0.3)
         .add(Attributes.FOLLOW_RANGE, 30.0)
         .add(Attributes.ATTACK_DAMAGE, 6.0);
   }

   @Override
   protected void registerGoals() {
      this.goalSelector.addGoal(0, new FloatGoal(this));
      this.goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
      this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.3, true));
      this.goalSelector.addGoal(3, new FollowOwnerGoal(this, 1.2, 6.0F, 2.5F));
      this.goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.8));
      this.goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 8.0F));
      this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
      this.targetSelector.addGoal(1, new OwnerHurtByTargetGoal(this));
      this.targetSelector.addGoal(2, new OwnerHurtTargetGoal(this));
      this.targetSelector.addGoal(3, new HurtByTargetGoal(this));
   }

   @Override
   protected void customServerAiStep(ServerLevel level) {
      super.customServerAiStep(level);
      if (this.tickCount % HEAL_INTERVAL == 0 && this.getHealth() < this.getMaxHealth()) {
         if (!this.isTame()) {
            this.heal(1.0F);
            return;
         }
         boolean inDanger = !level.getEntitiesOfClass(Monster.class, this.getBoundingBox().inflate(7.0, 1.0, 7.0)).isEmpty();
         int amount = inDanger ? 1 : 4;
         this.heal(amount);
         level.sendParticles(ParticleTypes.HEART, this.getX(), this.getY(0.8), this.getZ(), amount, 0.4, 0.3, 0.4, 0.0);
      }
   }

   @Override
   public InteractionResult mobInteract(Player player, InteractionHand hand) {
      if (hand != InteractionHand.MAIN_HAND || !player.getItemInHand(hand).isEmpty()) {
         return super.mobInteract(player, hand);
      }
      if (this.isTame() && !this.isOwnedBy(player)) {
         return InteractionResult.PASS;
      }
      if (!this.level().isClientSide()) {
         if (!this.isTame()) {
            this.tame(player);
            this.setOrderedToSit(false);
            this.voice("giggle");
         } else if (player.isShiftKeyDown()) {
            this.setOrderedToSit(false);
            this.setInSittingPose(false);
            this.setOwner(null);
            this.setTame(false, true);
            this.voice("sadoh");
         } else {
            this.setOrderedToSit(!this.isOrderedToSit());
            this.voice("huh");
         }
         this.getNavigation().stop();
         this.setTarget(null);
      }
      return InteractionResult.SUCCESS;
   }

   private void voice(String kind) {
      SoundEvent sound = ModSounds.random(this.girlType.sound(kind), this.random);
      if (sound != null) {
         this.playSound(sound);
      }
   }

   @Override
   protected @Nullable SoundEvent getAmbientSound() {
      return this.random.nextInt(4) == 0 ? ModSounds.random(this.girlType.sound("giggle"), this.random) : null;
   }

   @Override
   protected @Nullable SoundEvent getHurtSound(DamageSource source) {
      SoundEvent sound = ModSounds.random(this.girlType.sound("hmph"), this.random);
      return sound != null ? sound : super.getHurtSound(source);
   }

   @Override
   public boolean doHurtTarget(ServerLevel level, Entity target) {
      this.triggerAnim("attack", "attack" + this.random.nextInt(3));
      return super.doHurtTarget(level, target);
   }

   /** Companions never fight each other or their owner. */
   @Override
   public boolean wantsToAttack(LivingEntity target, LivingEntity owner) {
      return target != owner && !(target instanceof GirlEntity);
   }

   @Override
   public boolean isFood(ItemStack stack) {
      return false;
   }

   @Override
   public boolean canMate(Animal partner) {
      return false;
   }

   @Override
   public boolean canFallInLove() {
      return false;
   }

   @Override
   public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
      return null;
   }

   /** There are no child variants of any character, whatever the saved or commanded age. */
   @Override
   public void setAge(int age) {
      super.setAge(Math.max(0, age));
   }

   @Override
   protected boolean canBeABaby() {
      return false;
   }

   @Override
   public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
      controllers.add(new AnimationController<GirlEntity>("movement", 4, state -> {
         String name = this.girlType.idle;
         if (this.isInSittingPose() || this.isPassenger()) {
            name = this.girlType.sit != null ? this.girlType.sit : name;
         } else if (state.isMoving()) {
            String moving = this.isAggressive() ? this.girlType.run : this.girlType.walk;
            name = moving != null ? moving : name;
         }
         return name == null ? PlayState.STOP : state.setAndContinue(RawAnimation.begin().thenLoop(name));
      }));
      if (this.girlType.hasAttackAnimations) {
         AnimationController<GirlEntity> attack = new AnimationController<>("attack", 2, state -> PlayState.STOP);
         for (int i = 0; i < 3; i++) {
            attack.triggerableAnim("attack" + i, RawAnimation.begin().thenPlay("attack" + i));
         }
         controllers.add(attack);
      }
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.animationCache;
   }
}
