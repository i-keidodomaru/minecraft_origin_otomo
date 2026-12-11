package io.github.ikeidodomaru.otomo.client;

import io.github.ikeidodomaru.otomo.Otomo;
import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;

public class OtomoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ModelLayerRegistry.registerModelLayer(CompanionModel.LAYER, CompanionModel::createBodyLayer);
		for (GeneratedCompanions.Spec spec : GeneratedCompanions.ALL) {
			EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Otomo.TYPES.get(spec.id()),
					context -> new CompanionRenderer(context, spec));
		}
	}
}
