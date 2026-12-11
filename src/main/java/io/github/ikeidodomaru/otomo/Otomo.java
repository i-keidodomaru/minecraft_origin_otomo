package io.github.ikeidodomaru.otomo;

import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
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
	/** 呼び出しアイテム（id → アイテム）。 */
	public static final Map<String, CompanionBellItem> BELLS = new LinkedHashMap<>();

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

			ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, id(spec.id() + "_bell"));
			CompanionBellItem bell = Registry.register(BuiltInRegistries.ITEM, itemKey,
					new CompanionBellItem(type, new Item.Properties().stacksTo(1).setId(itemKey)));
			BELLS.put(spec.id(), bell);
		}

		ResourceKey<CreativeModeTab> tabKey = ResourceKey.create(Registries.CREATIVE_MODE_TAB, id("companions"));
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, tabKey, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.otomo.companions"))
				.icon(() -> new ItemStack(BELLS.values().iterator().next()))
				.displayItems((params, output) -> BELLS.values().forEach(output::accept))
				.build());

		if (GeneratedCompanions.FOLLOW_ACROSS_DIMENSIONS) {
			ServerEntityLevelChangeEvents.AFTER_PLAYER_CHANGE_LEVEL.register(Otomo::bringCompanions);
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
