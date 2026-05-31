package org.turtlemandev.mythrise.entity;

import org.turtlemandev.mythrise.sound.MythriseSounds;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KarkaEntity extends PathAwareEntity implements GeoEntity {
	private static final TrackedData<Integer> FEEDINGS = DataTracker.registerData(KarkaEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int FEEDINGS_TO_DOMESTICATE = 15;
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
	private static final RawAnimation RUN = RawAnimation.begin().thenLoop("Run");
	private static final RawAnimation SWIM = RawAnimation.begin().thenLoop("swim");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public KarkaEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(FEEDINGS, 0);
	}

	public static DefaultAttributeContainer.Builder createKarkaAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 40.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.2);
	}

	public static boolean canSpawn(EntityType<KarkaEntity> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random) {
		return MythriseEntities.canChickenLikeSpawn(type, world, spawnReason, pos, random);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(3, new LookAroundGoal(this));
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (stack.isOf(Items.ROTTEN_FLESH) || stack.isOf(Items.POISONOUS_POTATO)) {
			if (!this.getWorld().isClient) {
				this.feedAndMaybeDomesticate(player, stack);
			}

			return ActionResult.success(this.getWorld().isClient);
		}

		if (stack.isOf(Items.SADDLE) && this.isAlive()) {
			if (!this.getWorld().isClient) {
				this.transformToDomestic(player, stack);
			}

			return ActionResult.success(this.getWorld().isClient);
		}

		return super.interactMob(player, hand);
	}

	private void feedAndMaybeDomesticate(PlayerEntity player, ItemStack stack) {
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}

		this.playSound(MythriseSounds.KARKA_EAT, 1.0F, 0.9F + this.random.nextFloat() * 0.2F);
		if (this.getWorld() instanceof ServerWorld serverWorld) {
			serverWorld.spawnParticles(ParticleTypes.HAPPY_VILLAGER, this.getX(), this.getBodyY(0.65D), this.getZ(), 10, 0.45D, 0.35D, 0.45D, 0.02D);
		}

		int feedings = this.dataTracker.get(FEEDINGS) + 1;
		this.dataTracker.set(FEEDINGS, feedings);

		if (feedings >= FEEDINGS_TO_DOMESTICATE) {
			this.transformToDomestic(player, ItemStack.EMPTY);
		}
	}

	private void transformToDomestic(PlayerEntity player, ItemStack saddle) {
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		KarkaDomesticEntity domestic = MythriseEntities.KARKA_DOMESTIC.create(serverWorld);
		if (domestic == null) {
			return;
		}

		domestic.refreshPositionAndAngles(this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch());
		domestic.setHealth(Math.min(domestic.getMaxHealth(), this.getHealth()));
		serverWorld.spawnEntity(domestic);

		if (!saddle.isEmpty() && !player.getAbilities().creativeMode) {
			saddle.decrement(1);
		}

		this.discard();
	}

	@Override
	public void tick() {
		super.tick();
		this.setAir(this.getMaxAir());
		this.floatInWater();
	}

	@Override
	public boolean damage(DamageSource source, float amount) {
		if (source.isOf(DamageTypes.DROWN)) {
			return false;
		}

		return super.damage(source, amount);
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putInt("Feedings", this.dataTracker.get(FEEDINGS));
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		if (nbt.contains("Feedings")) {
			this.dataTracker.set(FEEDINGS, nbt.getInt("Feedings"));
		}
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

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (this.isTouchingWater()) {
				return state.setAndContinue(SWIM);
			}

			if (this.isSprinting() && this.isMovingHorizontally()) {
				return state.setAndContinue(RUN);
			}

			if (state.isMoving() || this.isMovingHorizontally()) {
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
