package io.github.ikeidodomaru.otomo.client;

import io.github.ikeidodomaru.otomo.Otomo;
import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import io.github.ikeidodomaru.otomo.generated.GeneratedModels;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.core.registries.BuiltInClientRegistries;

public class OtomoClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		for (String model : GeneratedModels.MODELS.keySet()) {
			ModelLayerRegistry.registerModelLayer(CompanionModel.layer(model), () -> CompanionModel.createLayer(model));
		}
		for (GeneratedCompanions.Spec spec : GeneratedCompanions.ALL) {
			EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Otomo.TYPES.get(spec.id()),
					context -> new CompanionRenderer(context, spec));
		}
	}
}
