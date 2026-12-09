package com.pvz2mod.world;

import com.pvz2mod.Pvz2Mod;
import com.pvz2mod.entity.PlantKind;
import com.pvz2mod.system.CampaignManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;

public class NeighborhoodGenerator {
    private static boolean generated = false;
    private static BlockPos davesPorchPos;

    public static void onPlayerJoin(ServerPlayer player) {
        if (!generated) {
            generateNeighborhood(player.serverLevel(), player.blockPosition());
            generated = true;
            if (davesPorchPos != null) {
                player.teleportTo(davesPorchPos.getX() + 0.5, davesPorchPos.getY(), davesPorchPos.getZ() + 0.5);
            }
        }
        player.displayClientMessage(Component.translatable("message.pvz2.welcome_subtitle"), true);
    }

    public static void generateNeighborhood(ServerLevel level, BlockPos center) {
        int baseY = level.getHeight(Heightmap.Types.WORLD_SURFACE_WG, center.getX(), center.getZ());
        BlockPos origin = new BlockPos(center.getX(), baseY, center.getZ());

        // 1. Nivelación semi-plana y pradera con flores y pinos alrededor
        for (int dx = -42; dx <= 42; dx++) {
            for (int dz = -42; dz <= 42; dz++) {
                BlockPos p = origin.offset(dx, -1, dz);
                level.setBlockAndUpdate(p, ((dx + dz) & 1) == 0 ? Blocks.GRASS_BLOCK.defaultBlockState() : Blocks.MOSS_BLOCK.defaultBlockState());
                for (int dy = 0; dy < 6; dy++) {
                    level.setBlockAndUpdate(p.above(dy + 1), Blocks.AIR.defaultBlockState());
                }
                if (Math.abs(dx) > 30 && Math.abs(dz) > 30 && level.random.nextInt(14) == 0) {
                    level.setBlockAndUpdate(p.above(), Blocks.POPPY.defaultBlockState());
                } else if (Math.abs(dx) > 34 && Math.abs(dz) > 34 && level.random.nextInt(32) == 0) {
                    buildPineTree(level, p.above());
                }
            }
        }

        // 2. Plaza central con fuente
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                level.setBlockAndUpdate(origin.offset(dx, -1, dz), Blocks.STONE_BRICKS.defaultBlockState());
            }
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                boolean rim = Math.abs(dx) == 2 || Math.abs(dz) == 2;
                level.setBlockAndUpdate(origin.offset(dx, 0, dz), rim ? Blocks.QUARTZ_SLAB.defaultBlockState() : Blocks.WATER.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(origin.offset(0, 1, 0), Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState());
        level.setBlockAndUpdate(origin.offset(0, 2, 0), Blocks.WATER.defaultBlockState());

        // 3. 4 calles principales en cruz
        for (int i = -36; i <= 36; i++) {
            for (int w = -2; w <= 2; w++) {
                level.setBlockAndUpdate(origin.offset(i, -1, w), Blocks.GRAY_CONCRETE.defaultBlockState());
                level.setBlockAndUpdate(origin.offset(w, -1, i), Blocks.GRAY_CONCRETE.defaultBlockState());
            }
        }

        // 4. Casas en línea recta con patio, piscina y aldeanos
        buildHouse(level, origin.offset(12, 0, -14), true);   // Casa de Dave
        buildHouse(level, origin.offset(24, 0, -14), false);
        buildHouse(level, origin.offset(-18, 0, -14), false);
        buildHouse(level, origin.offset(12, 0, 8), false);
        buildHouse(level, origin.offset(-18, 0, 8), false);

        davesPorchPos = origin.offset(16, 0, -11);
        CampaignManager.setDavesDoorPos(origin.offset(16, 0, -9));
        CampaignManager.setZombieSpawnEdge(origin.offset(16, 0, -2));
    }

    private static void buildHouse(ServerLevel level, BlockPos corner, boolean isDavesHouse) {
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 5; z++) {
                BlockPos lawn = corner.offset(x, -1, z + 6);
                level.setBlockAndUpdate(lawn, ((x + z) % 2 == 0) ? Blocks.LIME_WOOL.defaultBlockState() : Blocks.GREEN_WOOL.defaultBlockState());
            }
        }
        for (int x = 1; x < 8; x++) {
            for (int z = -4; z < -1; z++) {
                level.setBlockAndUpdate(corner.offset(x, -1, z), Blocks.WATER.defaultBlockState());
            }
        }
        for (int x = 0; x < 9; x++) {
            for (int z = 0; z < 6; z++) {
                for (int y = 0; y < 5; y++) {
                    boolean wall = x == 0 || x == 8 || z == 0 || z == 5 || y == 4;
                    BlockPos pos = corner.offset(x, y, z);
                    if (y == 4) {
                        level.setBlockAndUpdate(pos, (isDavesHouse ? Blocks.RED_TERRACOTTA : Blocks.SPRUCE_PLANKS).defaultBlockState());
                    } else if (wall) {
                        level.setBlockAndUpdate(pos, (isDavesHouse ? Blocks.WHITE_CONCRETE : Blocks.OAK_PLANKS).defaultBlockState());
                    }
                }
            }
        }
        level.setBlockAndUpdate(corner.offset(4, 0, 5), Blocks.AIR.defaultBlockState());
        level.setBlockAndUpdate(corner.offset(4, 1, 5), Blocks.AIR.defaultBlockState());

        if (isDavesHouse) {
            BlockPos chestPos = corner.offset(2, 0, 2);
            level.setBlockAndUpdate(chestPos, Blocks.CHEST.defaultBlockState());
            if (level.getBlockEntity(chestPos) instanceof ChestBlockEntity chest) {
                chest.setItem(0, new ItemStack(Pvz2Mod.DAVES_POT));
                chest.setItem(1, new ItemStack(Pvz2Mod.SUN_ITEM, 12));
                chest.setItem(2, new ItemStack(Pvz2Mod.SEED_ITEMS.get(PlantKind.SUNFLOWER), 4));
                chest.setItem(3, new ItemStack(Pvz2Mod.SEED_ITEMS.get(PlantKind.PEASHOOTER), 4));
                chest.setItem(4, new ItemStack(Pvz2Mod.SEED_ITEMS.get(PlantKind.WALLNUT), 2));
                chest.setItem(5, new ItemStack(Pvz2Mod.SEED_ITEMS.get(PlantKind.CHERRY_BOMB), 1));
            }
        } else {
            Villager villager = EntityType.VILLAGER.create(level, EntitySpawnReason.STRUCTURE);
            if (villager != null) {
                villager.setPos(corner.getX() + 4.5, corner.getY() + 0.5, corner.getZ() + 3.0);
                level.addFreshEntity(villager);
            }
        }
    }

    private static void buildPineTree(ServerLevel level, BlockPos base) {
        for (int y = 0; y < 5; y++) {
            level.setBlockAndUpdate(base.above(y), Blocks.SPRUCE_LOG.defaultBlockState());
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlockAndUpdate(base.offset(dx, 3, dz), Blocks.SPRUCE_LEAVES.defaultBlockState());
                level.setBlockAndUpdate(base.offset(dx, 4, dz), Blocks.SPRUCE_LEAVES.defaultBlockState());
            }
        }
        level.setBlockAndUpdate(base.above(5), Blocks.SPRUCE_LEAVES.defaultBlockState());
    }
}
