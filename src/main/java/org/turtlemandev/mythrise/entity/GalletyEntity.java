package org.turtlemandev.mythrise.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GalletyEntity extends PathAwareEntity implements GeoEntity {
	private static final TrackedData<Integer> GENDER = DataTracker.registerData(GalletyEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final TrackedData<Boolean> CHASING_TARGET = DataTracker.registerData(GalletyEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("Idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
	private static final RawAnimation RUN = RawAnimation.begin().thenLoop("run");
	private static final RawAnimation FLEXIONES = RawAnimation.begin().thenPlay("flexiones");
	private static final RawAnimation ATTACK_1 = RawAnimation.begin().thenPlay("Atack1");
	private static final RawAnimation ATTACK_2 = RawAnimation.begin().thenPlay("Atack2");
	private static final RawAnimation ATTACK_3 = RawAnimation.begin().thenPlay("Atack3");
	private static final RawAnimation ATTACK_4 = RawAnimation.begin().thenPlay("Atack4");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int passiveTicks;
	private int flexionesTicks;
	private boolean queuedAttackKicks;

	public GalletyEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createGalletyAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 100.0)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 8.0)
			.add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 0.5)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 32.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.35);
	}

	public static boolean canSpawn(EntityType<GalletyEntity> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random) {
		return MythriseEntities.canChickenLikeSpawn(type, world, spawnReason, pos, random);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new GalletyAttackGoal(this, 1.1));
		this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(4, new LookAroundGoal(this));
		this.targetSelector.add(1, new RevengeGoal(this));
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(GENDER, 0);
		builder.add(CHASING_TARGET, false);
	}

	@Override
	public EntityData initialize(ServerWorldAccess world, LocalDifficulty difficulty, SpawnReason spawnReason, EntityData entityData) {
		EntityData data = super.initialize(world, difficulty, spawnReason, entityData);
		this.setFemale(this.random.nextBoolean());
		return data;
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putInt("Gender", this.dataTracker.get(GENDER));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);

		if (nbt.contains("Gender")) {
			this.dataTracker.set(GENDER, nbt.getInt("Gender"));
		}
	}

	public boolean isFemale() {
		return this.dataTracker.get(GENDER) == 1;
	}

	public void setFemale(boolean female) {
		this.dataTracker.set(GENDER, female ? 1 : 0);
	}

	public boolean isChasingTarget() {
		return this.dataTracker.get(CHASING_TARGET);
	}

	private void setChasingTarget(boolean chasingTarget) {
		this.dataTracker.set(CHASING_TARGET, chasingTarget);
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.getWorld().isClient) {
			this.setChasingTarget(this.getTarget() != null);
		}

		if (this.getTarget() != null) {
			this.flexionesTicks = 0;
			this.passiveTicks = 0;
			return;
		}

		if (this.flexionesTicks > 0) {
			this.flexionesTicks--;
			this.getNavigation().stop();
			this.setVelocity(0.0, this.getVelocity().y, 0.0);
			return;
		}

		if (!this.getWorld().isClient) {
			this.passiveTicks++;

			if (this.passiveTicks >= 400) {
				this.flexionesTicks = 70;
				this.passiveTicks = 0;
				this.triggerAnim("movement", "flexiones");
			}
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		boolean damaged = super.damage(source, amount);

		if (damaged) {
			this.flexionesTicks = 0;
			this.passiveTicks = 0;
			this.stopTriggeredAnim("movement", "flexiones");

			if (source.getAttacker() instanceof PlayerEntity player) {
				this.setTarget(player);
			}
		}

		return damaged;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (state.getController().isPlayingTriggeredAnimation()) {
				return PlayState.CONTINUE;
			}

			if (state.isMoving() && this.isChasingTarget()) {
				return state.setAndContinue(RUN);
			}

			if (state.isMoving()) {
				return state.setAndContinue(WALK);
			}

			return state.setAndContinue(IDLE);
		})
			.triggerableAnim("flexiones", FLEXIONES)
			.triggerableAnim("attack1", ATTACK_1)
			.triggerableAnim("attack2", ATTACK_2)
			.triggerableAnim("attack3", ATTACK_3)
			.triggerableAnim("attack4", ATTACK_4));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.animationCache;
	}

	AttackAnimation beginAttackAnimation() {
		this.flexionesTicks = 0;
		this.passiveTicks = 0;
		this.stopTriggeredAnim("movement", "flexiones");

		AttackAnimation attack = switch (this.random.nextInt(4)) {
			case 0 -> AttackAnimation.ATTACK_1;
			case 1 -> AttackAnimation.ATTACK_2;
			case 2 -> AttackAnimation.ATTACK_3;
			default -> AttackAnimation.ATTACK_4;
		};

		this.queuedAttackKicks = attack.kicks();
		this.triggerAnim("movement", attack.triggerName());
		return attack;
	}

	void applyQueuedAttackEffects(Entity target) {
		if (!this.queuedAttackKicks) {
			return;
		}

		Vec3d push = target.getPos().subtract(this.getPos()).normalize().multiply(0.45);
		target.addVelocity(push.x, 0.18, push.z);
		target.velocityModified = true;
		this.queuedAttackKicks = false;
	}

	record AttackAnimation(String triggerName, int hitDelayTicks, boolean kicks) {
		static final AttackAnimation ATTACK_1 = new AttackAnimation("attack1", 8, false);
		static final AttackAnimation ATTACK_2 = new AttackAnimation("attack2", 8, false);
		static final AttackAnimation ATTACK_3 = new AttackAnimation("attack3", 6, false);
		static final AttackAnimation ATTACK_4 = new AttackAnimation("attack4", 7, true);
	}
}
