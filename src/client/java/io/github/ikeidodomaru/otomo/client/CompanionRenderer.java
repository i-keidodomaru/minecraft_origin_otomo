package io.github.ikeidodomaru.otomo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.ikeidodomaru.otomo.CompanionEntity;
import io.github.ikeidodomaru.otomo.Otomo;
import io.github.ikeidodomaru.otomo.generated.GeneratedCompanions;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;

public class CompanionRenderer extends MobRenderer<CompanionEntity, LivingEntityRenderState, CompanionModel> {
	private final Identifier texture;
	private final float scale;

	public CompanionRenderer(EntityRendererProvider.Context context, GeneratedCompanions.Spec spec) {
		super(context, new CompanionModel(context.bakeLayer(CompanionModel.layer(spec.model())), spec.model()), 0.4F * spec.modelScale());
		this.texture = Otomo.id("textures/entity/" + spec.id() + ".png");
		this.scale = spec.modelScale();
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return this.texture;
	}

	@Override
	protected void scale(LivingEntityRenderState state, PoseStack poseStack) {
		poseStack.scale(this.scale, this.scale, this.scale);
	}
}
