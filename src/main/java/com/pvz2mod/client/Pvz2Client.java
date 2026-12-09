package com.pvz2mod.client;

import com.pvz2mod.Pvz2Mod;
import com.pvz2mod.client.model.PvzPlantModel;
import com.pvz2mod.entity.PlantEntity;
import com.pvz2mod.entity.PlantKind;
import com.pvz2mod.entity.PvzZombieEntity;
import com.pvz2mod.entity.ZombieKind;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.state.ZombieRenderState;
import net.minecraft.resources.ResourceLocation;

public class Pvz2Client implements ClientModInitializer {
    public static final ModelLayerLocation PLANT_LAYER = new ModelLayerLocation(Pvz2Mod.id("pvz_plant"), "main");

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(PLANT_LAYER, PvzPlantModel::createBodyLayer);

        for (PlantKind kind : PlantKind.values()) {
            final ResourceLocation tex = Pvz2Mod.id("textures/entity/" + kind.id + ".png");
            EntityRendererRegistry.register(Pvz2Mod.PLANT_ENTITIES.get(kind), ctx ->
                    new MobRenderer<PlantEntity, LivingEntityRenderState, PvzPlantModel>(
                            ctx, new PvzPlantModel(ctx.bakeLayer(PLANT_LAYER)), 0.45F) {
                        @Override
                        public LivingEntityRenderState createRenderState() {
                            return new LivingEntityRenderState();
                        }

                        @Override
                        public ResourceLocation getTextureLocation(LivingEntityRenderState state) {
                            return tex;
                        }
                    });
        }

        for (ZombieKind zKind : ZombieKind.values()) {
            final ResourceLocation zTex = Pvz2Mod.id("textures/entity/" + zKind.id + ".png");
            EntityRendererRegistry.register(Pvz2Mod.ZOMBIE_ENTITIES.get(zKind), ctx ->
                    new MobRenderer<PvzZombieEntity, ZombieRenderState, ZombieModel<ZombieRenderState>>(
                            ctx, new ZombieModel<>(ctx.bakeLayer(ModelLayers.ZOMBIE)), 0.5F * zKind.scale) {
                        @Override
                        public ZombieRenderState createRenderState() {
                            return new ZombieRenderState();
                        }

                        @Override
                        public ResourceLocation getTextureLocation(ZombieRenderState state) {
                            return zTex;
                        }
                    });
        }

        EntityRendererRegistry.register(Pvz2Mod.PEA_PROJECTILE, ThrownItemRenderer::new);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("pvz_menu").executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    mc.execute(() -> mc.setScreen(new PvzMenuScreen()));
                    return 1;
                }))
        );
    }
}
