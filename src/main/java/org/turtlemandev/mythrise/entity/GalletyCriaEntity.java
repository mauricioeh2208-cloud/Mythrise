package org.turtlemandev.mythrise.entity;

import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class GalletyCriaEntity extends PathAwareEntity implements GeoEntity {
	private static final TrackedData<Integer> GENDER = DataTracker.registerData(GalletyCriaEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int GROW_UP_AGE = 24000;
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int ageTicks;

	public GalletyCriaEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createGalletyCriaAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 14.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.24)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 16.0);
	}

	public static boolean canSpawn(EntityType<GalletyCriaEntity> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random) {
		return MythriseEntities.canChickenLikeSpawn(type, world, spawnReason, pos, random);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new WanderAroundFarGoal(this, 0.8));
		this.goalSelector.add(2, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
		this.goalSelector.add(3, new LookAroundGoal(this));
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(GENDER, 0);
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
		nbt.putInt("AgeTicks", this.ageTicks);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);

		if (nbt.contains("Gender")) {
			this.dataTracker.set(GENDER, nbt.getInt("Gender"));
		}

		if (nbt.contains("AgeTicks")) {
			this.ageTicks = nbt.getInt("AgeTicks");
		}
	}

	public boolean isFemale() {
		return this.dataTracker.get(GENDER) == 1;
	}

	public void setFemale(boolean female) {
		this.dataTracker.set(GENDER, female ? 1 : 0);
	}

	@Override
	public void tick() {
		super.tick();

		if (!this.getWorld().isClient) {
			this.ageTicks++;

			if (this.ageTicks >= GROW_UP_AGE) {
				this.growUp();
			}
		}
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (state.isMoving()) {
				return state.setAndContinue(WALK);
			}

			return state.setAndContinue(IDLE);
		}));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.animationCache;
	}

	private void growUp() {
		if (!(this.getWorld() instanceof ServerWorld serverWorld)) {
			return;
		}

		GalletyEntity adult = MythriseEntities.GALLETY.create(serverWorld);
		if (adult == null) {
			return;
		}

		adult.copyPositionAndRotation(this);
		adult.setFemale(this.isFemale());
		adult.setHealth(adult.getMaxHealth());

		if (this.hasCustomName()) {
			adult.setCustomName(this.getCustomName());
			adult.setCustomNameVisible(this.isCustomNameVisible());
		}

		serverWorld.spawnEntity(adult);
		this.discard();
	}
}
