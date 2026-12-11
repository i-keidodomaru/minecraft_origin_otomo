package io.github.ikeidodomaru.otomo;

import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * お供の共通クラス。飼い主についていくだけで、戦わず、どんなダメージも受けない（/kill だけは通す）。
 * 2体の違い（大きさ・速さ・見た目）は data/companions.json で決める。
 */
public class CompanionEntity extends PathfinderMob implements OwnableEntity {
	private @Nullable EntityReference<LivingEntity> owner;

	public CompanionEntity(EntityType<? extends CompanionEntity> type, Level level) {
		super(type, level);
		this.setPersistenceRequired();
	}

	public static AttributeSupplier.Builder createAttributes(GeneratedCompanions.Spec spec) {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 20.0)
				.add(Attributes.MOVEMENT_SPEED, spec.speed())
				.add(Attributes.FOLLOW_RANGE, 32.0);
	}

	@Override
	protected void registerGoals() {
		this.goalSelector.addGoal(0, new FloatGoal(this));
		this.goalSelector.addGoal(1, new FollowOwnerGoal(this, 1.0,
				(float) GeneratedCompanions.START_DISTANCE, (float) GeneratedCompanions.STOP_DISTANCE));
		this.goalSelector.addGoal(2, new WaterAvoidingRandomStrollGoal(this, 0.8));
		this.goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8.0F));
		this.goalSelector.addGoal(4, new RandomLookAroundGoal(this));
	}

	// ---------------------------------------------------------------- 飼い主

	@Override
	public @Nullable EntityReference<LivingEntity> getOwnerReference() {
		return this.owner;
	}

	public void setOwner(@Nullable LivingEntity owner) {
		this.owner = EntityReference.of(owner);
	}

	public boolean isOwnedBy(LivingEntity entity) {
		return this.owner != null && this.owner.getUUID().equals(entity.getUUID());
	}

	@Override
	protected void addAdditionalSaveData(ValueOutput output) {
		super.addAdditionalSaveData(output);
		EntityReference.store(this.owner, output, "Owner");
	}

	@Override
	protected void readAdditionalSaveData(ValueInput input) {
		super.readAdditionalSaveData(input);
		this.owner = EntityReference.readWithOldOwnerConversion(input, "Owner", this.level());
	}

	// ---------------------------------------------------------------- 追従・ワープ

	/** 飼い主が同じディメンションにいて、ワープする距離より離れているか。 */
	public boolean shouldTeleportToOwner() {
		LivingEntity owner = this.getOwner();
		double d = GeneratedCompanions.TELEPORT_DISTANCE;
		return owner != null && !owner.isSpectator()
				&& owner.level().dimension().equals(this.level().dimension())
				&& this.distanceToSqr(owner) >= d * d;
	}

	/** 飼い主のまわり（2〜3ブロック）の安全な足場へワープする。見つからなければ何もしない。 */
	public boolean tryToTeleportToOwner() {
		LivingEntity owner = this.getOwner();
		return owner != null && this.teleportAround(owner.blockPosition());
	}

	private boolean teleportAround(BlockPos center) {
		for (int attempt = 0; attempt < 10; attempt++) {
			int dx = this.random.nextIntBetweenInclusive(-3, 3);
			int dz = this.random.nextIntBetweenInclusive(-3, 3);
			if (Math.abs(dx) < 2 && Math.abs(dz) < 2) {
				continue;
			}
			int dy = this.random.nextIntBetweenInclusive(-1, 1);
			BlockPos pos = center.offset(dx, dy, dz);
			if (this.canTeleportTo(pos)) {
				this.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, this.getYRot(), this.getXRot());
				this.getNavigation().stop();
				this.resetFallDistance();
				return true;
			}
		}
		return false;
	}

	/** 足元が固く（葉っぱは除く）、溶岩や水の中でなく、体が埋まらない場所か。 */
	private boolean canTeleportTo(BlockPos pos) {
		if (WalkNodeEvaluator.getPathTypeStatic(this, pos) != PathType.WALKABLE) {
			return false;
		}
		if (this.level().getBlockState(pos.below()).getBlock() instanceof LeavesBlock) {
			return false;
		}
		BlockPos delta = pos.subtract(this.blockPosition());
		return this.level().noCollision(this, this.getBoundingBox().move(delta))
				&& !this.level().containsAnyLiquid(this.getBoundingBox().move(delta));
	}

	/** 奈落に落ちたら、飼い主のそば（いなければワールドの初期スポーン地点）へ戻す。 */
	@Override
	protected void onBelowWorld() {
		this.setDeltaMovement(0.0, 0.0, 0.0);
		this.resetFallDistance();
		LivingEntity owner = this.getOwner();
		if (owner != null && owner.level() == this.level()) {
			if (this.teleportAround(owner.blockPosition())) {
				return;
			}
			this.snapTo(owner.getX(), owner.getY(), owner.getZ(), this.getYRot(), this.getXRot());
			return;
		}
		if (this.level() instanceof ServerLevel server) {
			BlockPos spawn = server.getRespawnData().pos();
			BlockPos top = server.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
			this.snapTo(top.getX() + 0.5, top.getY(), top.getZ() + 0.5, this.getYRot(), this.getXRot());
		}
	}

	// ---------------------------------------------------------------- 無敵・敵対されない・消えない

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
		// /kill（generic_kill）だけは通す。それ以外のダメージはすべて無効で、ノックバックもしない。
		if (source.is(DamageTypes.GENERIC_KILL)) {
			return super.hurtServer(level, source, damage);
		}
		return false;
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true;
	}

	@Override
	public boolean canBeSeenAsEnemy() {
		return false;
	}

	@Override
	public boolean removeWhenFarAway(double distSqr) {
		return false;
	}

	@Override
	public boolean requiresCustomPersistence() {
		return true;
	}

	@Override
	public boolean canBeLeashed() {
		return false;
	}

	@Override
	protected int calculateFallDamage(double fallDistance, float damageModifier) {
		return 0;
	}
}
