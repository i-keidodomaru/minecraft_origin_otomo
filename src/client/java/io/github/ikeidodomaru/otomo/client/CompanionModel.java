package io.github.ikeidodomaru.otomo.client;

import io.github.ikeidodomaru.otomo.Otomo;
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

/**
 * 仮の見た目：頭・鼻先・耳・胴・4本足・しっぽの小さな四つ足。
 * 画像をもらってデザインが決まったら、キャラごとのモデルに差し替える。
 * テクスチャの展開図は tools/generate.py の entity_texture と合わせてある。
 */
public class CompanionModel extends EntityModel<LivingEntityRenderState> {
	public static final ModelLayerLocation LAYER = new ModelLayerLocation(Otomo.id("companion"), "main");

	private final ModelPart head;
	private final ModelPart tail;
	private final ModelPart rightHindLeg;
	private final ModelPart leftHindLeg;
	private final ModelPart rightFrontLeg;
	private final ModelPart leftFrontLeg;

	public CompanionModel(ModelPart root) {
		super(root);
		this.head = root.getChild("head");
		this.tail = root.getChild("tail");
		this.rightHindLeg = root.getChild("right_hind_leg");
		this.leftHindLeg = root.getChild("left_hind_leg");
		this.rightFrontLeg = root.getChild("right_front_leg");
		this.leftFrontLeg = root.getChild("left_front_leg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		// 地面は y=24。足の長さ4、胴の高さ5。
		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create()
						.texOffs(0, 0).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 5.0F)
						.texOffs(22, 0).addBox(-1.5F, -0.5F, -7.0F, 3.0F, 2.0F, 2.0F),
				PartPose.offset(0.0F, 16.0F, -4.0F));
		head.addOrReplaceChild("right_ear",
				CubeListBuilder.create().texOffs(0, 12).addBox(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F),
				PartPose.offset(-2.0F, -4.0F, -2.0F));
		head.addOrReplaceChild("left_ear",
				CubeListBuilder.create().texOffs(0, 12).mirror().addBox(-1.0F, -2.0F, -0.5F, 2.0F, 2.0F, 1.0F),
				PartPose.offset(2.0F, -4.0F, -2.0F));
		root.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 16).addBox(-3.0F, -5.0F, -4.5F, 6.0F, 5.0F, 9.0F),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		root.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(32, 24).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F),
				PartPose.offsetAndRotation(0.0F, 16.5F, 4.5F, -0.5F, 0.0F, 0.0F));
		CubeListBuilder leg = CubeListBuilder.create().texOffs(32, 16).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F);
		root.addOrReplaceChild("right_hind_leg", leg, PartPose.offset(-2.0F, 20.0F, 3.5F));
		root.addOrReplaceChild("left_hind_leg", leg, PartPose.offset(2.0F, 20.0F, 3.5F));
		root.addOrReplaceChild("right_front_leg", leg, PartPose.offset(-2.0F, 20.0F, -3.5F));
		root.addOrReplaceChild("left_front_leg", leg, PartPose.offset(2.0F, 20.0F, -3.5F));
		return LayerDefinition.create(mesh, 64, 64);
	}

	@Override
	public void setupAnim(LivingEntityRenderState state) {
		super.setupAnim(state);
		this.head.xRot = state.xRot * Mth.DEG_TO_RAD;
		this.head.yRot = state.yRot * Mth.DEG_TO_RAD;
		float pos = state.walkAnimationPos;
		float speed = state.walkAnimationSpeed;
		this.rightHindLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		this.leftHindLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.4F * speed;
		this.rightFrontLeg.xRot = Mth.cos(pos * 0.6662F + Mth.PI) * 1.4F * speed;
		this.leftFrontLeg.xRot = Mth.cos(pos * 0.6662F) * 1.4F * speed;
		// しっぽは歩くと左右にゆれ、止まっていてもゆっくりゆれる。
		this.tail.yRot = Mth.cos(pos * 0.6662F) * 0.6F * speed + Mth.sin(state.ageInTicks * 0.1F) * 0.15F;
	}
}
