package io.github.ikeidodomaru.otomo.client;

import io.github.ikeidodomaru.otomo.Otomo;
import io.github.ikeidodomaru.otomo.generated.GeneratedModels;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import org.jspecify.annotations.Nullable;

/**
 * お供のモデル。形は tools/models.py から生成した GeneratedModels で決まる。
 * 部品の名前で動きを付ける（ある部品だけ動く）。
 */
public class CompanionModel extends EntityModel<LivingEntityRenderState> {
	private final Map<String, ModelPart> parts = new HashMap<>();

	public CompanionModel(ModelPart root, String model) {
		super(root);
		for (GeneratedModels.Part part : GeneratedModels.MODELS.get(model)) {
			ModelPart parent = part.parent() == null ? root : this.parts.get(part.parent());
			this.parts.put(part.name(), parent.getChild(part.name()));
		}
	}

	public static ModelLayerLocation layer(String model) {
		return new ModelLayerLocation(Otomo.id(model), "main");
	}

	public static LayerDefinition createLayer(String model) {
		MeshDefinition mesh = new MeshDefinition();
		Map<String, PartDefinition> defined = new HashMap<>();
		for (GeneratedModels.Part part : GeneratedModels.MODELS.get(model)) {
			CubeListBuilder cubes = CubeListBuilder.create();
			for (GeneratedModels.Cube c : part.cubes()) {
				cubes.texOffs(c.u(), c.v()).mirror(c.mirror()).addBox(c.x(), c.y(), c.z(), c.width(), c.height(), c.depth());
			}
			PartDefinition parent = part.parent() == null ? mesh.getRoot() : defined.get(part.parent());
			defined.put(part.name(), parent.addOrReplaceChild(part.name(), cubes,
					PartPose.offset(part.pivotX(), part.pivotY(), part.pivotZ())));
		}
		return LayerDefinition.create(mesh, 64, 64);
	}

	private @Nullable ModelPart part(String name) {
		return this.parts.get(name);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		float age = state.ageInTicks;
		float swing = Mth.cos(pos * 0.6662F) * 1.2F * speed;

		ModelPart head = this.part("head");
		if (head != null) {
			head.xRot = state.xRot * Mth.DEG_TO_RAD;
			head.yRot = state.yRot * Mth.DEG_TO_RAD;
		}
		this.rotateX("right_leg", swing);
		this.rotateX("left_leg", -swing);
		this.rotateX("right_arm", -swing * 0.8F);
		this.rotateX("left_arm", swing * 0.8F);

		// しっぽ：歩くと大きく、止まっていてもゆっくり左右にゆれる。
		ModelPart tail = this.part("tail");
		if (tail != null) {
			tail.yRot = swing * 0.5F + Mth.sin(age * 0.1F) * 0.25F;
		}
		// 羽：いつもぱたぱた動く。歩くと速くなる。
		float flap = Mth.sin(age * (1.2F + speed)) * 0.5F;
		ModelPart rightWing = this.part("right_wing");
		if (rightWing != null) {
			rightWing.yRot = 0.35F + flap;
		}
		ModelPart leftWing = this.part("left_wing");
		if (leftWing != null) {
			leftWing.yRot = -0.35F - flap;
		}
		// 触角・耳：少しだけゆれる。
		float bob = Mth.sin(age * 0.15F) * 0.08F;
		this.rotateZ("right_antenna", -bob);
		this.rotateZ("left_antenna", bob);
		this.rotateZ("right_ear", -bob * 0.5F);
		this.rotateZ("left_ear", bob * 0.5F);
	}

	private void rotateX(String name, float angle) {
		ModelPart part = this.part(name);
		if (part != null) {
			part.xRot = angle;
		}
	}

	private void rotateZ(String name, float angle) {
		ModelPart part = this.part(name);
		if (part != null) {
			part.zRot = angle;
		}
	}
}
