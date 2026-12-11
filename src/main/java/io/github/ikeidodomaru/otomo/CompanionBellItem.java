package io.github.ikeidodomaru.otomo;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

/**
 * 呼び出しアイテム（companions.json の summon_items が true のときだけゲームに入る）。
 * 右クリックで、使った人を飼い主にしてお供を呼ぶ。
 * 1人につき各種類1体まで：すでに連れているお供は、呼び直すと手元に来る（2体目は増えない）。
 * アイテムは減らない。
 */
public class CompanionBellItem extends Item {
	private final EntityType<CompanionEntity> type;

	public CompanionBellItem(EntityType<CompanionEntity> type, Properties properties) {
		super(properties);
		this.type = type;
	}

	public EntityType<CompanionEntity> companionType() {
		return this.type;
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (!(level instanceof ServerLevel server)) {
			return InteractionResult.SUCCESS;
		}
		CompanionEntity companion = summon(server, player, this.type);
		if (companion != null) {
			player.sendOverlayMessage(Component.translatable("message.otomo.summoned", companion.getDisplayName()));
		}
		return InteractionResult.SUCCESS_SERVER;
	}

	/** 飼い主のそばにお供を呼ぶ。同じ種類がすでにいれば、新しく作らずに呼び寄せる。 */
	public static CompanionEntity summon(ServerLevel level, Player player, EntityType<CompanionEntity> type) {
		// 同じ世界にいる同じ種類の自分のお供は、1体だけ残して呼び寄せる（ほかは片付ける）。
		CompanionEntity kept = null;
		for (CompanionEntity existing : Otomo.companionsOf(level, player)) {
			if (existing.getType() != type) {
				continue;
			}
			if (kept == null) {
				kept = existing;
			} else {
				existing.discard();
			}
		}
		if (kept == null) {
			kept = type.create(level, EntitySpawnReason.SPAWN_ITEM_USE);
			if (kept == null) {
				return null;
			}
			kept.setOwner(player);
			kept.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
			level.addFreshEntity(kept);
		}
		if (!kept.tryToTeleportToOwner()) {
			kept.snapTo(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
		}
		return kept;
	}
}
