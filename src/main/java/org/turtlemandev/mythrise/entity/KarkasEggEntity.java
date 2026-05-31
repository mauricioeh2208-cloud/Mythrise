package org.turtlemandev.mythrise.entity;

import org.turtlemandev.mythrise.sound.MythriseSounds;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class KarkasEggEntity extends PathAwareEntity implements GeoEntity {
	private static final int HATCH_TIME_TICKS = 600;
	private static final int CRACK_START_TICKS = 540;
	private static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	private static final RawAnimation CRACK = RawAnimation.begin().thenPlayAndHold("crack");
	private final AnimatableInstanceCache animationCache = GeckoLibUtil.createInstanceCache(this);
	private int hatchTicks;
	private boolean crackStarted;

	public KarkasEggEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
		super(entityType, world);
	}

	public static DefaultAttributeContainer.Builder createKarkasEggAttributes() {
		return PathAwareEntity.createMobAttributes()
			.add(EntityAttributes.GENERIC_MAX_HEALTH, 8.0)
			.add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.0)
			.add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.8);
	}

	@Override
	public void tick() {
		super.tick();
		this.getNavigation().stop();
		this.setVelocity(0.0D, this.getVelocity().y, 0.0D);

		if (this.getWorld().isClient) {
			return;
		}

		this.hatchTicks++;

		if (!this.crackStarted && this.hatchTicks >= CRACK_START_TICKS) {
			this.crackStarted = true;
			this.playSound(MythriseSounds.KARKAS_EGG_CRACK, 1.0F, 1.0F);
			this.triggerAnim("movement", "crack");
		}

		if (this.hatchTicks >= HATCH_TIME_TICKS && this.getWorld() instanceof ServerWorld serverWorld) {
			KarkaBebeEntity baby = MythriseEntities.KARKA_BEBE.create(serverWorld);
			if (baby != null) {
				baby.randomizeVariant();
				baby.refreshPositionAndAngles(this.getX(), this.getY(), this.getZ(), this.getYaw(), this.getPitch());
				serverWorld.spawnEntity(baby);
			}

			this.discard();
		}
	}

	@Override
	public void writeCustomDataToNbt(NbtCompound nbt) {
		super.writeCustomDataToNbt(nbt);
		nbt.putInt("HatchTicks", this.hatchTicks);
		nbt.putBoolean("CrackStarted", this.crackStarted);
	}

	@Override
	public void readCustomDataFromNbt(NbtCompound nbt) {
		super.readCustomDataFromNbt(nbt);
		this.hatchTicks = nbt.getInt("HatchTicks");
		this.crackStarted = nbt.getBoolean("CrackStarted");
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "movement", 5, state -> {
			if (state.getController().isPlayingTriggeredAnimation()) {
				return PlayState.CONTINUE;
			}

			return state.setAndContinue(IDLE);
		}).triggerableAnim("crack", CRACK));
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.animationCache;
	}
}
