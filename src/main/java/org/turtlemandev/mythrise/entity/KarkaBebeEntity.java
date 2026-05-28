package org.turtlemandev.mythrise.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundFarGoal;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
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
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KarkaBebeEntity extends HostileEntity implements GeoEntity {
	private static final TrackedData<Integer> FEEDINGS = DataTracker.registerData(KarkaBebeEntity.class, TrackedDataHandlerRegistry.INTEGER);
	private static final int FEEDINGS_TO_GROW = 8;
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation WALK = RawAnimation.begin().thenLoop("walk");
	private static final RawAnimation ATTACK_1 = RawAnimation.begin().thenPlay("rasgu\u00c3\u00b1o1");
	private static final RawAnimation ATTACK_2 = RawAnimation.begin().thenPlay("rasgu\u00c3\u00b1o2");
	private static final RawAnimation ATTACK_3 = RawAnimation.begin().thenPlay("rasgu\u00c3\u00b1o3");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);

	public KarkaBebeEntity(EntityType<? extends HostileEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createKarkaBebeAttributes() {
		return HostileEntity.createHostileAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
			.add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
			.add(EntityAttributes.GENERIC_FOLLOW_RANGE, 24.0);
	}

	public static boolean canSpawn(EntityType<KarkaBebeEntity> type, ServerWorldAccess world, SpawnReason spawnReason, BlockPos pos, Random random) {
		return MythriseEntities.canChickenLikeSpawn(type, world, spawnReason, pos, random);
	}

	@Override
	protected void initDataTracker(DataTracker.Builder builder) {
		super.initDataTracker(builder);
		builder.add(FEEDINGS, 0);
	}

	@Override
	protected void initGoals() {
		this.goalSelector.add(1, new KarkaBebeAttackGoal(this, 1.2));
		this.goalSelector.add(2, new WanderAroundFarGoal(this, 0.9));
		this.goalSelector.add(3, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
		this.goalSelector.add(4, new LookAroundGoal(this));
		this.targetSelector.add(1, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
	}

	@Override
	public ActionResult interactMob(PlayerEntity player, Hand hand) {
		ItemStack stack = player.getStackInHand(hand);
		if (stack.isOf(Items.ROTTEN_FLESH) || stack.isOf(Items.POISONOUS_POTATO)) {
			if (!this.getWorld().isClient) {
				this.feedAndMaybeGrow(player, stack);
			}

			return ActionResult.success(this.getWorld().isClient);
		}

		return super.interactMob(player, hand);
	}

	private void feedAndMaybeGrow(PlayerEntity player, ItemStack stack) {
		if (!player.getAbilities().creativeMode) {
			stack.decrement(1);
		}

		int feedings = this.dataTracker.get(FEEDINGS) + 1;
		this.dataTracker.set(FEEDINGS, feedings);

		if (feedings >= FEEDINGS_TO_GROW && this.getWorld() instanceof ServerWorld serverWorld) {
			KarkaEntity karka = MythriseEntities.KARKA.create(serverWorld);
			if (karka == null) {
				return;
			}

			karka.refreshPositionAndAngles(this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch());
			serverWorld.spawnEntity(karka);
			this.discard();
		}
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

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (state.getController().isPlayingTriggeredAnimation()) {
				return PlayState.CONTINUE;
			}

			if (state.isMoving() || this.isMovingHorizontally()) {
				return state.setAndContinue(WALK);
			}

			return state.setAndContinue(IDLE);
		})
			.triggerableAnim("attack1", ATTACK_1)
			.triggerableAnim("attack2", ATTACK_2)
			.triggerableAnim("attack3", ATTACK_3));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.animationCache;
	}

	AttackAnimation beginAttackAnimation() {
		AttackAnimation attack = switch (this.random.nextInt(3)) {
			case 0 -> AttackAnimation.ATTACK_1;
			case 1 -> AttackAnimation.ATTACK_2;
			default -> AttackAnimation.ATTACK_3;
		};

		this.triggerAnim("movement", attack.triggerName());
		return attack;
	}

	record AttackAnimation(String triggerName, int hitDelayTicks) {
		static final AttackAnimation ATTACK_1 = new AttackAnimation("attack1", 7);
		static final AttackAnimation ATTACK_2 = new AttackAnimation("attack2", 7);
		static final AttackAnimation ATTACK_3 = new AttackAnimation("attack3", 7);
	}
}
