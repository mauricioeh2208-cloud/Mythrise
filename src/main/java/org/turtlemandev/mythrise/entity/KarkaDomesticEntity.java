package org.turtlemandev.mythrise.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.JumpingMount;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KarkaDomesticEntity extends PathAwareEntity implements GeoEntity, JumpingMount {
	private static final TrackedData<Boolean> RUNNING = DataTracker.registerData(KarkaDomesticEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
	private static final RawAnimation RUN = RawAnimation.begin().thenLoop("Run");
	private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("swim");
	private static final RawAnimation DEAD = RawAnimation.begin().thenPlayAndHold("dead");
	private static final double SEAT_FORWARD_OFFSET = -0.15;
	private static final double SEAT_HEIGHT_OFFSET = 0.80;
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private boolean waterJumping;

	public KarkaDomesticEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createKarkaDomesticAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.25);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(RUNNING, false);
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		if (this.isAlive() && !player.shouldCancelInteraction() && !this.hasPassengers()) {
			if (!this.getWorld().isClient) {
				player.startRiding(this);
			}

			return ActionResult.success(this.getWorld().isClient);
		}

		return super.interactMob(player, hand);
	}

	@Override
	public void travel(Vec3d movementInput) {
		LivingEntity rider = this.getControllingPassenger();

		if (this.isAlive() && rider instanceof PlayerEntity player) {
			this.setYaw(player.getYaw());
			this.prevYaw = this.getYaw();
			this.setBodyYaw(this.getYaw());
			this.setHeadYaw(this.getYaw());
			this.setRunning(player.isSprinting() && player.forwardSpeed > 0.0F);

			float forward = player.forwardSpeed;
			if (forward < 0.0F) {
				forward *= 0.35F;
			}

			boolean inWater = this.isTouchingWater();
			float sideways = player.sidewaysSpeed * 0.35F;
			float speed = inWater ? 0.11F : this.isRunning() ? 0.36F : 0.18F;
			this.setMovementSpeed(speed);

			if (this.isLogicalSideForUpdatingMovement()) {
				if (inWater) {
					double vertical = this.waterJumping ? 0.18D : movementInput.y;
					super.travel(new Vec3d(sideways, vertical, forward));
					this.applyMountedWaterRise();
				} else {
					super.travel(new Vec3d(sideways, movementInput.y, forward));
				}
			} else {
				this.setVelocity(Vec3d.ZERO);
			}

			return;
		}

		this.setRunning(false);
		this.waterJumping = false;
		super.travel(movementInput);
	}

	@Override
	public LivingEntity getControllingPassenger() {
		Entity passenger = this.getFirstPassenger();
		return passenger instanceof PlayerEntity player ? player : null;
	}

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return !this.hasPassengers() && passenger instanceof PlayerEntity;
	}

	@Override
	public boolean canSprintAsVehicle() {
		return true;
	}

	@Override
	protected void updatePassengerPosition(Entity passenger, PositionUpdater positionUpdater) {
		if (!this.hasPassenger(passenger)) {
			return;
		}

		Vec3d seat = new Vec3d(0.0, SEAT_HEIGHT_OFFSET, SEAT_FORWARD_OFFSET).rotateY((float) -Math.toRadians(this.getYaw()));
		positionUpdater.accept(passenger, this.getX() + seat.x, this.getY() + seat.y, this.getZ() + seat.z);
	}

	@Override
	public void onPassengerLookAround(Entity passenger) {
		if (passenger == this.getControllingPassenger()) {
			this.setYaw(passenger.getYaw());
			this.setBodyYaw(this.getYaw());
			this.setHeadYaw(this.getYaw());
		}
	}

	@Override
	public void tick() {
		super.tick();
		this.setAir(this.getMaxAir());

		if (!this.hasPassengers()) {
			this.setRunning(false);
			this.waterJumping = false;
		}

		if (!this.isTouchingWater()) {
			this.waterJumping = false;
		}

		if (!this.hasPassengers()) {
			this.floatInWater();
		}
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (source.isOf(DamageTypes.DROWN)) {
			return false;
		}

		return super.damage(source, amount);
	}

	@Override
	protected void updatePostDeath() {
		this.deathTime++;

		if (this.deathTime >= 35 && !this.getWorld().isClient()) {
			this.remove(Entity.RemovalReason.KILLED);
		}
	}

	public boolean isRunning() {
		return this.dataTracker.get(RUNNING);
	}

	private void setRunning(boolean running) {
		this.dataTracker.set(RUNNING, running);
	}

	public boolean isMovingHorizontally() {
		Vec3d velocity = this.getVelocity();
		return velocity.x * velocity.x + velocity.z * velocity.z > 0.0008;
	}

	private void floatInWater() {
		if (!this.isAlive() || !this.isTouchingWater()) {
			return;
		}

		double waterHeight = this.getFluidHeight(FluidTags.WATER);
		if (waterHeight <= 0.0D) {
			return;
		}

		Vec3d velocity = this.getVelocity();
		double y = velocity.y;

		if (waterHeight > 0.9D && y < 0.02D) {
			y = Math.min(y + 0.018D, 0.02D);
		} else if (waterHeight <= 0.9D && y > 0.0D) {
			y *= 0.55D;
		}

		this.setVelocity(velocity.x, Math.max(y, -0.015D), velocity.z);
		this.fallDistance = 0.0F;
	}

	private void applyMountedWaterRise() {
		if (!this.waterJumping || !this.isTouchingWater()) {
			return;
		}

		Vec3d velocity = this.getVelocity();
		this.setVelocity(velocity.x, Math.max(velocity.y + 0.08D, 0.16D), velocity.z);
		this.velocityModified = true;
		this.fallDistance = 0.0F;
	}

	@Override
	public void setJumpStrength(int strength) {
		this.waterJumping = strength > 0 && this.isTouchingWater();
	}

	@Override
	public boolean canJump() {
		return this.isTouchingWater();
	}

	@Override
	public void startJumping(int height) {
		if (this.isTouchingWater()) {
			this.waterJumping = true;
		}
	}

	@Override
	public void stopJumping() {
		this.waterJumping = false;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (this.deathTime > 0 || this.isDead()) {
				state.getController().setAnimationSpeed(1.0D);
				return state.setAndContinue(DEAD);
			}

			if (this.isTouchingWater()) {
				state.getController().setAnimationSpeed(1.35D);
				return state.setAndContinue(SWIM);
			}

			state.getController().setAnimationSpeed(1.0D);

			if (this.isRunning() && this.isMovingHorizontally()) {
				return state.setAndContinue(RUN);
			}

			if (this.isMovingHorizontally()) {
				return state.setAndContinue(WALK);
			}

			return state.setAndContinue(IDLE);
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.animationCache;
	}
}
