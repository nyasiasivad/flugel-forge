package com.flugel.client;

import com.flugel.FlugelMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Draws angel-style wings and a floating halo on any player who has the Flugel "winged" marker effect. */
public class FlugelWingsLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation WINGS_TEXTURE = new ResourceLocation(FlugelMod.MOD_ID, "textures/entity/wings.png");
    private static final ResourceLocation HALO_TEXTURE = new ResourceLocation(FlugelMod.MOD_ID, "textures/entity/halo.png");

    private final ModelPart wings;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart halo;

    public FlugelWingsLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
        this.wings = buildWings();
        this.leftWing = wings.getChild("left_wing");
        this.rightWing = wings.getChild("right_wing");
        this.halo = buildHalo();
    }

    // ---------------------------------------------------------------- wings model

    private static ModelPart buildWings() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        float[] longLen = {13, 17, 20, 20, 17, 13};
        float[] shortLen = {9, 12, 13, 12, 9};

        for (int side = 0; side < 2; side++) {
            float sign = side == 0 ? 1.0f : -1.0f; // +x is the player's left
            PartDefinition wing = root.addOrReplaceChild(
                    side == 0 ? "left_wing" : "right_wing",
                    CubeListBuilder.create(),
                    PartPose.offset(sign * 2.0f, 2.0f, 2.4f));

            for (int i = 0; i < longLen.length; i++) {
                float roll = 0.05f + 0.30f * i;
                wing.addOrReplaceChild("long" + i,
                        CubeListBuilder.create().texOffs(0, 0)
                                .addBox(-2.0f, -longLen[i], 0.5f, 4.0f, longLen[i], 1.0f),
                        PartPose.offsetAndRotation(0, 0, 0, -0.30f, 0, sign * roll));
            }
            for (int i = 0; i < shortLen.length; i++) {
                float roll = 0.20f + 0.30f * i;
                wing.addOrReplaceChild("short" + i,
                        CubeListBuilder.create().texOffs(12, 0)
                                .addBox(-2.0f, -shortLen[i], -0.5f, 4.0f, shortLen[i], 1.0f),
                        PartPose.offsetAndRotation(0, 0, 0, -0.30f, 0, sign * roll));
            }
        }
        return LayerDefinition.create(mesh, 32, 32).bakeRoot();
    }

    // ---------------------------------------------------------------- halo model

    private static ModelPart buildHalo() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        addRing(root, "outer", 5.0f, 4.5f, 0.0f);
        addRing(root, "inner", 3.4f, 3.0f, 0.4f);
        return LayerDefinition.create(mesh, 16, 16).bakeRoot();
    }

    /** An octagon ring made of 8 thin boxes. */
    private static void addRing(PartDefinition root, String name, float radius, float segLen, float yOffset) {
        for (int k = 0; k < 8; k++) {
            float phi = (float) (k * Math.PI / 4.0);
            float x = radius * Mth.cos(phi);
            float z = radius * Mth.sin(phi);
            float yaw = -phi - (float) (Math.PI / 2.0);
            root.addOrReplaceChild(name + k,
                    CubeListBuilder.create().texOffs(0, 0)
                            .addBox(-segLen / 2.0f, 0.0f, -0.5f, segLen, 0.8f, 1.0f),
                    PartPose.offsetAndRotation(x, yOffset, z, 0, yaw, 0));
        }
    }

    // ---------------------------------------------------------------- rendering

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        if (!player.hasEffect(FlugelMod.WINGED.get())) return;
        if (player.isInvisible() || player.isSpectator()) return;

        // ----- wings: follow the torso so they tilt when sneaking
        float sweep; // how far back the wings are swept (radians)
        if (player.getAbilities().flying) {
            sweep = 0.35f + 0.35f * Mth.sin(ageInTicks * 0.4f);
        } else if (!player.isOnGround()) {
            sweep = 0.30f + 0.12f * Mth.sin(ageInTicks * 0.25f);
        } else {
            sweep = 0.22f + 0.04f * Mth.sin(ageInTicks * 0.07f);
        }
        leftWing.yRot = -sweep;
        rightWing.yRot = sweep;

        PlayerModel<AbstractClientPlayer> model = getParentModel();

        poseStack.pushPose();
        model.body.translateAndRotate(poseStack);
        VertexConsumer wingConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(WINGS_TEXTURE));
        wings.render(poseStack, wingConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        poseStack.popPose();

        // ----- halo: floats above the head, follows its position (so sneaking moves it) but stays level
        ModelPart head = model.head;
        poseStack.pushPose();
        poseStack.translate(head.x / 16.0f, head.y / 16.0f, head.z / 16.0f);
        halo.y = -13.0f + 0.5f * Mth.sin(ageInTicks * 0.1f);
        halo.yRot = ageInTicks * 0.04f;
        VertexConsumer haloConsumer = buffer.getBuffer(RenderType.entityCutoutNoCull(HALO_TEXTURE));
        halo.render(poseStack, haloConsumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }
}
