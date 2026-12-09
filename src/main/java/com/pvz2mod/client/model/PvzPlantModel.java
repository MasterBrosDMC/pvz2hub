package com.pvz2mod.client.model;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class PvzPlantModel extends EntityModel<LivingEntityRenderState> {
    private final ModelPart head;

    public PvzPlantModel(ModelPart root) {
        super(root);
        this.head = root.getChild("head");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("base_leaves", CubeListBuilder.create()
                .texOffs(0, 24).addBox(-6.0F, 22.0F, -6.0F, 12.0F, 2.0F, 12.0F),
                PartPose.ZERO);

        root.addOrReplaceChild("stem", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-1.5F, 12.0F, -1.5F, 3.0F, 10.0F, 3.0F),
                PartPose.ZERO);

        PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
                .texOffs(12, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F),
                PartPose.offset(0.0F, 12.0F, 0.0F));

        head.addOrReplaceChild("snout", CubeListBuilder.create()
                .texOffs(12, 19).addBox(-2.5F, -6.5F, -10.0F, 5.0F, 5.0F, 5.0F),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(LivingEntityRenderState state) {
        super.setupAnim(state);
        this.head.yRot = state.yRot * ((float) Math.PI / 180F);
    }
}
