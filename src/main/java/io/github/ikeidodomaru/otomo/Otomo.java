package io.github.ikeidodomaru.otomo;

import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import java.util.HashMap;
import java.util.Iterator;
import java.util.UUID;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityLevelChangeEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;

public class Otomo implements ModInitializer {
	public static final String MOD_ID = "otomo";

	/** お供の種類（id → EntityType）。順番は data/companions.json のとおり。 */
	public static final Map<String, EntityType<CompanionEntity>> TYPES = new LinkedHashMap<>();
	/** 呼び出しの鈴（id → アイテム）。summon_items が false なら空のまま。 */
	public static final Map<String, CompanionBellItem> BELLS = new LinkedHashMap<>();

	/**
	 * 「もうお供をもらった」印。プレイヤーに保存され、死んでも消えない。
	 * これがあるプレイヤーには、二度と自動でお供が来ない。
	 */
	public static final AttachmentType<Boolean> WELCOMED = AttachmentRegistry.create(id("welcomed"),
			builder -> builder.persistent(Codec.BOOL).copyOnDeath());

	/** 入ってからお供が来るまでの待ち時間（2秒）。 */
	private static final int WELCOME_DELAY_TICKS = 40;
	private static final Map<UUID, Integer> PENDING_WELCOME = new HashMap<>();

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		for (GeneratedCompanions.Spec spec : GeneratedCompanions.ALL) {
			ResourceKey<EntityType<?>> typeKey = ResourceKey.create(Registries.ENTITY_TYPE, id(spec.id()));
			EntityType<CompanionEntity> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, typeKey,
					EntityType.Builder.<CompanionEntity>of(CompanionEntity::new, MobCategory.CREATURE)
							.sized(spec.width(), spec.height())
							.eyeHeight(spec.height() * 0.8F)
							.fireImmune()
							.clientTrackingRange(10)
							.build(typeKey));
			FabricDefaultAttributeRegistry.register(type, CompanionEntity.createAttributes(spec));
			TYPES.put(spec.id(), type);
		}

		if (GeneratedCompanions.SUMMON_ITEMS) {
			registerBells();
		}
		if (GeneratedCompanions.WELCOME_ON_FIRST_JOIN) {
			// 入った直後はまわりの地面がまだ読み込まれていないことがあるので、少し待ってから呼ぶ。
			ServerPlayerEvents.JOIN.register(player -> PENDING_WELCOME.put(player.getUUID(), WELCOME_DELAY_TICKS));
			ServerTickEvents.END_SERVER_TICK.register(server -> {
				Iterator<Map.Entry<UUID, Integer>> it = PENDING_WELCOME.entrySet().iterator();
				while (it.hasNext()) {
					Map.Entry<UUID, Integer> entry = it.next();
					if (entry.getValue() > 0) {
						entry.setValue(entry.getValue() - 1);
						continue;
					}
					it.remove();
					ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
					if (player != null && player.isAlive()) {
						welcome(player.level(), player);
					}
				}
			});
		}
		ServerPlayerEvents.AFTER_RESPAWN.register(Otomo::followRespawn);
		if (GeneratedCompanions.FOLLOW_ACROSS_DIMENSIONS) {
			ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(Otomo::bringCompanions);
		}
	}

	/** 呼び出しの鈴とクリエイティブタブ（companions.json の summon_items が true のときだけ）。 */
	private static void registerBells() {
		for (GeneratedCompanions.Spec spec : GeneratedCompanions.ALL) {
			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(spec.id() + "_bell"));
			CompanionBellItem bell = Registry.register(BuiltInRegistries.ITEM, itemKey,
					new CompanionBellItem(TYPES.get(spec.id()), new Item.Properties().stacksTo(1).setId(itemKey)));
			BELLS.put(spec.id(), bell);
		}
		ResourceKey<CreativeModeTab> tabKey = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("companions"));
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tabKey, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.otomo.companions"))
				.icon(() -> new ItemStack(BELLS.values().iterator().next()))
				.displayItems((params, output) -> BELLS.values().forEach(output::accept))
				.build());
	}

	/**
	 * 初めてワールドに入ったプレイヤーのそばに、お供を全員1回だけ呼ぶ。
	 * もう呼んだことがあれば何もしない。呼んだお供を返す。
	 */
	public static List<CompanionEntity> welcome(ServerLevel level, Player player) {
		List<CompanionEntity> arrived = new ArrayList<>();
		if (player.getAttachedOrElse(WELCOMED, false)) {
			return arrived;
		}
		player.setAttached(WELCOMED, true);
		for (EntityType<CompanionEntity> type : TYPES.values()) {
			CompanionEntity companion = CompanionBellItem.summon(level, player, type);
			if (companion != null) {
				arrived.add(companion);
				player.sendSystemMessage(Component.translatable("message.otomo.welcome", companion.getDisplayName()));
			}
		}
		return arrived;
	}

	/** 飼い主が死んで生き返ったら（エンドから戻ったときも）、お供も生き返った場所へ連れていく。 */
	private static void followRespawn(ServerPlayer oldPlayer, ServerPlayer newPlayer, boolean alive) {
		ServerLevel from = oldPlayer.level();
		ServerLevel to = newPlayer.level();
		for (CompanionEntity companion : companionsOf(from, newPlayer)) {
			Entity moved = companion.teleport(new TeleportTransition(to, newPlayer.position(), Vec3.ZERO,
					newPlayer.getYRot(), 0.0F, TeleportTransition.DO_NOTHING));
			if (moved instanceof CompanionEntity arrived) {
				arrived.tryToTeleportToOwner();
			}
		}
	}

	/** ある飼い主のお供のうち、いまメモリに読み込まれているものを集める。 */
	public static List<CompanionEntity> companionsOf(ServerLevel level, LivingEntity owner) {
		List<CompanionEntity> result = new ArrayList<>();
		level.getEntities(EntityTypeTest.forClass(CompanionEntity.class), c -> c.isAlive() && c.isOwnedBy(owner), result);
		return result;
	}

	/** 飼い主がネザーやエンドへ移動したら、元の世界にいたお供も連れていく。 */
	private static void bringCompanions(ServerPlayer player, ServerLevel origin, ServerLevel destination) {
		for (CompanionEntity companion : companionsOf(origin, player)) {
			Entity moved = companion.teleport(new TeleportTransition(destination, player.position(), Vec3.ZERO,
					player.getYRot(), 0.0F, TeleportTransition.DO_NOTHING));
			if (moved instanceof CompanionEntity arrived) {
				arrived.tryToTeleportToOwner();
			}
		}
	}
}
