// Made with Blockbench 5.1.6
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

public class Modelsifter_bearded<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation("modid", "sifter_bearded"), "main");
	private final ModelPart root;
	private final ModelPart leg1;
	private final ModelPart leg2;
	private final ModelPart leg3;
	private final ModelPart leg4;
	private final ModelPart body;
	private final ModelPart head;
	private final ModelPart jaw;
	private final ModelPart beard;
	private final ModelPart beard_front;
	private final ModelPart beard_back;
	private final ModelPart beard_right;
	private final ModelPart beard_left;

	public Modelsifter_bearded(ModelPart root) {
		this.root = root.getChild("root");
		this.leg1 = this.root.getChild("leg1");
		this.leg2 = this.root.getChild("leg2");
		this.leg3 = this.root.getChild("leg3");
		this.leg4 = this.root.getChild("leg4");
		this.body = this.root.getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.beard = this.head.getChild("beard");
		this.beard_front = this.beard.getChild("beard_front");
		this.beard_back = this.beard.getChild("beard_back");
		this.beard_right = this.beard.getChild("beard_right");
		this.beard_left = this.beard.getChild("beard_left");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
				PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition leg1 = root.addOrReplaceChild("leg1", CubeListBuilder.create().texOffs(56, 0).addBox(-2.0F, 0.0F,
				-2.0F, 4.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -14.0F, -2.0F));

		PartDefinition leg2 = root.addOrReplaceChild("leg2",
				CubeListBuilder.create().texOffs(70, 0).mirror()
						.addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(2.0F, -14.0F, -2.0F));

		PartDefinition leg3 = root.addOrReplaceChild("leg3",
				CubeListBuilder.create().texOffs(56, 0).mirror()
						.addBox(-2.0F, 0.0F, -1.0F, 4.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(2.0F, -14.0F, 2.0F));

		PartDefinition leg4 = root.addOrReplaceChild("leg4", CubeListBuilder.create().texOffs(70, 0).addBox(-2.0F, 0.0F,
				-1.0F, 4.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.0F, -14.0F, 2.0F));

		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 33).addBox(-4.0F,
				-5.0F, -3.0F, 8.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -16.0F, 0.0F));

		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 17)
						.addBox(-7.0F, -2.0F, -9.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(42, 30)
						.addBox(-7.0F, -3.0F, -8.98F, 14.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -5.0F, 0.0F));

		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(0, 0)
						.addBox(-7.0F, -3.0F, -14.0F, 14.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(42, 29)
						.addBox(-7.0F, 0.0F, -13.98F, 14.0F, 1.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -2.0F, 5.0F));

		PartDefinition beard = head.addOrReplaceChild("beard", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, -6.0F));

		PartDefinition beard_front = beard.addOrReplaceChild("beard_front", CubeListBuilder.create().texOffs(28, 33)
				.addBox(-7.0F, 0.0F, 0.0F, 14.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition beard_back = beard.addOrReplaceChild("beard_back", CubeListBuilder.create().texOffs(28, 40)
				.addBox(-7.0F, 0.0F, 0.0F, 14.0F, 7.0F, 0.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 11.0F));

		PartDefinition beard_right = beard.addOrReplaceChild("beard_right", CubeListBuilder.create().texOffs(0, 35)
				.addBox(0.0F, 0.0F, -5.5F, 0.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-6.0F, 0.0F, 5.5F));

		PartDefinition beard_left = beard.addOrReplaceChild("beard_left",
				CubeListBuilder.create().texOffs(0, 35).mirror()
						.addBox(0.0F, 0.0F, -5.5F, 0.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(6.0F, 0.0F, 5.5F));

		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}