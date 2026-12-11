package io.github.ikeidodomaru.otomo.test;

import io.github.ikeidodomaru.otomo.CompanionBellItem;
import io.github.ikeidodomaru.otomo.CompanionEntity;
import io.github.ikeidodomaru.otomo.Otomo;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

public class CompanionGameTests {
	private static EntityType<CompanionEntity> firstType() {
		return Otomo.TYPES.values().iterator().next();
	}

	/** 床を敷く（構造物の外まで広げる）。 */
	private static void floor(GameTestHelper helper, int x0, int x1, int z0, int z1) {
		for (int x = x0; x <= x1; x++) {
			for (int z = z0; z <= z1; z++) {
				helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
				for (int y = 1; y <= 3; y++) {
					helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
				}
			}
		}
	}

	@GameTest(maxTicks = 40)
	public void ignoresAllDamage(GameTestHelper helper) {
		floor(helper, 0, 7, 0, 7);
		ServerLevel level = helper.getLevel();
		for (EntityType<CompanionEntity> type : Otomo.TYPES.values()) {
			CompanionEntity companion = helper.spawn(type, new BlockPos(3, 1, 3));
			Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, new BlockPos(5, 1, 5));
			float max = companion.getMaxHealth();
			Vec3 before = companion.position();

			List<DamageSource> sources = List.of(
					level.damageSources().mobAttack(zombie),
					level.damageSources().playerAttack(helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL)),
					level.damageSources().lava(),
					level.damageSources().inFire(),
					level.damageSources().fall(),
					level.damageSources().drown(),
					level.damageSources().inWall(),
					level.damageSources().magic(),
					level.damageSources().wither(),
					level.damageSources().fellOutOfWorld());
			for (DamageSource source : sources) {
				helper.assertFalse(companion.hurtServer(level, source, 1000.0F), Component.literal("ダメージが通った: " + source.getMsgId()));
			}
			// TNT 並みの爆発をすぐそばで起こす。
			Vec3 at = helper.absoluteVec(new Vec3(3.5, 1.0, 4.5));
			level.explode(null, at.x, at.y, at.z, 4.0F, Level.ExplosionInteraction.NONE);

			helper.assertTrue(companion.isAlive(), Component.literal("お供が死んだ"));
			helper.assertTrue(companion.getHealth() == max, Component.literal("体力が減った: " + companion.getHealth()));
			helper.assertTrue(companion.getDeltaMovement().horizontalDistance() < 0.01, Component.literal("吹き飛ばされた"));
			helper.assertTrue(companion.position().distanceTo(before) < 0.5, Component.literal("位置が動いた"));
			helper.assertFalse(zombie.canAttack(companion), Component.literal("ゾンビに狙われる"));
			zombie.discard();

			// /kill だけは通る。
			companion.kill(level);
			helper.assertFalse(companion.isAlive(), Component.literal("/kill で消えない"));
		}
		helper.succeed();
	}

	/** 幅24ブロックの石の床（data/otomo-test/gametest/structure/field.snbt）の端と端に置く。 */
	@GameTest(structure = "otomo-test:field", maxTicks = 20)
	public void teleportsWhenFarFromOwner(GameTestHelper helper) {
		ArmorStand owner = helper.spawn(EntityTypes.ARMOR_STAND, new BlockPos(2, 1, 4));
		CompanionEntity companion = helper.spawn(firstType(), new BlockPos(20, 1, 4));
		companion.setOwner(owner);
		helper.assertTrue(companion.distanceTo(owner) >= 12.0F, Component.literal("最初から近い"));
		helper.succeedWhen(() -> helper.assertTrue(companion.distanceTo(owner) <= 4.5F,
				Component.literal("ワープしていない: 距離 " + companion.distanceTo(owner))));
	}

	/** 近くにいるときはワープせず、歩いてついてくる。 */
	@GameTest(structure = "otomo-test:field", maxTicks = 200)
	public void walksToOwnerWhenNear(GameTestHelper helper) {
		ArmorStand owner = helper.spawn(EntityTypes.ARMOR_STAND, new BlockPos(2, 1, 4));
		CompanionEntity companion = helper.spawn(firstType(), new BlockPos(11, 1, 4));
		companion.setOwner(owner);
		helper.succeedWhen(() -> helper.assertTrue(companion.distanceTo(owner) <= 3.5F,
				Component.literal("ついてこない: 距離 " + companion.distanceTo(owner))));
	}

	@GameTest(maxTicks = 20)
	public void doesNotDespawn(GameTestHelper helper) {
		CompanionEntity companion = helper.spawn(firstType(), new BlockPos(3, 1, 3));
		helper.assertTrue(companion.requiresCustomPersistence(), Component.literal("永続化されない"));
		helper.assertFalse(companion.removeWhenFarAway(10000.0), Component.literal("遠くで消える"));
		helper.succeed();
	}

	@GameTest(maxTicks = 20)
	public void bellSummonsOnlyOnePerKind(GameTestHelper helper) {
		floor(helper, 0, 7, 0, 7);
		ServerLevel level = helper.getLevel();
		var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		Vec3 p = helper.absoluteVec(new Vec3(3.5, 1.0, 3.5));
		player.snapTo(p.x, p.y, p.z, 0.0F, 0.0F);
		EntityType<CompanionEntity> type = firstType();
		CompanionEntity first = CompanionBellItem.summon(level, player, type);
		CompanionEntity second = CompanionBellItem.summon(level, player, type);
		helper.assertTrue(first == second, Component.literal("2体目ができた"));
		helper.assertTrue(first.isOwnedBy(player), Component.literal("飼い主が設定されない"));
		first.discard();
		helper.succeed();
	}

	/** 初めて入ったときに全員が来る。2回目は来ない（増えない）。 */
	@GameTest(maxTicks = 20)
	public void welcomeOnlyOnce(GameTestHelper helper) {
		floor(helper, 0, 7, 0, 7);
		ServerLevel level = helper.getLevel();
		var player = helper.makeMockPlayer(net.minecraft.world.level.GameType.SURVIVAL);
		Vec3 p = helper.absoluteVec(new Vec3(3.5, 1.0, 3.5));
		player.snapTo(p.x, p.y, p.z, 0.0F, 0.0F);
		List<CompanionEntity> first = Otomo.welcome(level, player);
		helper.assertTrue(first.size() == Otomo.TYPES.size(), Component.literal("全員来ていない: " + first.size()));
		for (CompanionEntity companion : first) {
			helper.assertTrue(companion.isOwnedBy(player), Component.literal("飼い主が設定されない"));
		}
		List<CompanionEntity> second = Otomo.welcome(level, player);
		helper.assertTrue(second.isEmpty(), Component.literal("2回目にも来た"));
		helper.assertTrue(Otomo.companionsOf(level, player).size() == Otomo.TYPES.size(), Component.literal("数が増えた"));
		first.forEach(CompanionEntity::discard);
		helper.succeed();
	}
}
