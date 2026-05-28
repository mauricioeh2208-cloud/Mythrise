package org.turtlemandev.mythrise.entity;

import java.util.EnumSet;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.util.Hand;

public class GalletyAttackGoal extends Goal {
	private static final int ATTACK_COOLDOWN_TICKS = 22;
	private final GalletyEntity mob;
	private final double speed;
	private int cooldownTicks;
	private int windupTicks;
	private LivingEntity pendingTarget;

	public GalletyAttackGoal(GalletyEntity mob, double speed) {
		this.mob = mob;
		this.speed = speed;
		this.setControls(EnumSet.of(Control.MOVE, Control.LOOK));
	}

	@Override
	public boolean canStart() {
		LivingEntity target = this.mob.getTarget();
		return target != null && target.isAlive();
	}

	@Override
	public boolean shouldContinue() {
		LivingEntity target = this.mob.getTarget();
		return target != null && target.isAlive();
	}

	@Override
	public void start() {
		this.mob.setAttacking(true);
		this.cooldownTicks = 0;
		this.windupTicks = 0;
		this.pendingTarget = null;
	}

	@Override
	public void stop() {
		this.mob.setAttacking(false);
		this.mob.getNavigation().stop();
		this.windupTicks = 0;
		this.pendingTarget = null;
	}

	@Override
	public boolean shouldRunEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		LivingEntity target = this.mob.getTarget();
		if (target == null) {
			return;
		}

		this.mob.getLookControl().lookAt(target, 30.0F, 30.0F);
		this.cooldownTicks = Math.max(0, this.cooldownTicks - 1);

		if (this.windupTicks > 0) {
			this.mob.getNavigation().stop();
			this.windupTicks--;

			if (this.windupTicks == 0 && this.pendingTarget != null && this.pendingTarget.isAlive()) {
				this.mob.swingHand(Hand.MAIN_HAND);

				if (this.mob.isInAttackRange(this.pendingTarget) && this.mob.tryAttack(this.pendingTarget)) {
					this.mob.applyQueuedAttackEffects(this.pendingTarget);
				}

				this.cooldownTicks = ATTACK_COOLDOWN_TICKS;
				this.pendingTarget = null;
			}

			return;
		}

		if (this.mob.isInAttackRange(target)) {
			this.mob.getNavigation().stop();

			if (this.cooldownTicks <= 0) {
				GalletyEntity.AttackAnimation attack = this.mob.beginAttackAnimation();
				this.pendingTarget = target;
				this.windupTicks = attack.hitDelayTicks();
			}

			return;
		}

		this.pendingTarget = null;
		this.mob.getNavigation().startMovingTo(target, this.speed);
	}
}
