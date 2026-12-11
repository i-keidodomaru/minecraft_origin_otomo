package io.github.ikeidodomaru.otomo;

import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.PathType;
import org.jspecify.annotations.Nullable;

/** 飼い主の後ろをついて歩く。近くでは止まり、離れすぎたらワープする（オオカミと同じ考え方）。 */
public class FollowOwnerGoal extends Goal {
	private final CompanionEntity companion;
	private final double speedModifier;
	private final float startDistance;
	private final float stopDistance;
	private final PathNavigation navigation;
	private @Nullable LivingEntity owner;
	private int timeToRecalcPath;
	private float oldWaterCost;

	public FollowOwnerGoal(CompanionEntity companion, double speedModifier, float startDistance, float stopDistance) {
		this.companion = companion;
		this.speedModifier = speedModifier;
		this.startDistance = startDistance;
		this.stopDistance = stopDistance;
		this.navigation = companion.getNavigation();
		this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
	}

	private boolean unableToMove(LivingEntity owner) {
		return owner.isSpectator() || this.companion.isPassenger()
				|| owner.level().dimension() != this.companion.level().dimension();
	}

	@Override
	public boolean canUse() {
		LivingEntity owner = this.companion.getOwner();
		if (owner == null || this.unableToMove(owner)) {
			return false;
		}
		if (this.companion.distanceToSqr(owner) < this.startDistance * this.startDistance) {
			return false;
		}
		this.owner = owner;
		return true;
	}

	@Override
	public boolean canContinueToUse() {
		if (this.owner == null || this.owner.isRemoved() || this.unableToMove(this.owner)) {
			return false;
		}
		if (this.companion.shouldTeleportToOwner()) {
			return true;
		}
		return !this.navigation.isDone()
				&& this.companion.distanceToSqr(this.owner) > this.stopDistance * this.stopDistance;
	}

	@Override
	public void start() {
		this.timeToRecalcPath = 0;
		this.oldWaterCost = this.companion.getPathfindingMalus(PathType.WATER);
		this.companion.setPathfindingMalus(PathType.WATER, 0.0F);
	}

	@Override
	public void stop() {
		this.owner = null;
		this.navigation.stop();
		this.companion.setPathfindingMalus(PathType.WATER, this.oldWaterCost);
	}

	@Override
	public boolean requiresUpdateEveryTick() {
		return true;
	}

	@Override
	public void tick() {
		if (this.owner == null) {
			return;
		}
		boolean farAway = this.companion.shouldTeleportToOwner();
		if (!farAway) {
			this.companion.getLookControl().setLookAt(this.owner, 10.0F, this.companion.getMaxHeadXRot());
		}
		if (--this.timeToRecalcPath <= 0) {
			this.timeToRecalcPath = this.adjustedTickDelay(10);
			if (farAway) {
				this.companion.tryToTeleportToOwner();
			} else {
				this.navigation.moveTo(this.owner, this.speedModifier);
			}
		}
	}
}
