package com.pvz2mod.system;

import com.pvz2mod.Pvz2Mod;
import com.pvz2mod.entity.PvzZombieEntity;
import com.pvz2mod.entity.ZombieKind;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.phys.AABB;

public class CampaignManager {
    public enum Stage {
        DAY("Día", 1.0),
        NIGHT("Noche", 2.0),
        POOL("Piscina", 2.5),
        ROOF("Tejado", 3.0),
        DESERT_PVZ2("Desierto PvZ 2", 3.5);

        public final String label;
        public final double baseDifficulty;

        Stage(String label, double baseDifficulty) {
            this.label = label;
            this.baseDifficulty = baseDifficulty;
        }
    }

    private static Stage currentStage = Stage.DAY;
    private static int currentDay = 1;
    private static int currentFlag = 1;
    private static boolean infiniteMode = false;
    private static boolean freePlayAfterFlags = false;
    private static double difficultyMultiplier = 1.0;

    private static int tickCounter = 0;
    private static int zombiesRemainingInFlag = 6;
    private static BlockPos davesDoorPos;
    private static BlockPos zombieSpawnEdge;

    public static void setDavesDoorPos(BlockPos pos) { davesDoorPos = pos; }
    public static BlockPos getDavesDoorPos() { return davesDoorPos; }
    public static void setZombieSpawnEdge(BlockPos pos) { zombieSpawnEdge = pos; }

    public static void startNextLevel(MinecraftServer server) {
        freePlayAfterFlags = false;
        currentFlag = 1;
        if (currentDay < 9 && (currentStage == Stage.DAY || currentStage == Stage.NIGHT)) {
            currentDay++;
            difficultyMultiplier = 1.0 + ((currentDay - 1) / 8.0);
            if (currentStage == Stage.NIGHT) difficultyMultiplier += 1.0;
        } else {
            currentDay = 1;
            int nextOrd = Math.min(Stage.values().length - 1, currentStage.ordinal() + 1);
            currentStage = Stage.values()[nextOrd];
            difficultyMultiplier = currentStage.baseDifficulty;
        }
        zombiesRemainingInFlag = (int) Math.round(6 * difficultyMultiplier);
        broadcast(server, Component.literal("§a[" + currentStage.label + " - Nivel " + currentDay + "] §fDificultad: " + String.format("%.2fx", difficultyMultiplier)));
    }

    public static void startInfiniteMode(MinecraftServer server) {
        infiniteMode = true;
        freePlayAfterFlags = false;
        currentFlag = 1;
        difficultyMultiplier = 2.5;
        zombiesRemainingInFlag = 12;
        broadcast(server, Component.literal("§c[Supervivencia Infinita] §f¡Sobrevive hasta dificultad 10x!"));
    }

    public static void tickServer(MinecraftServer server) {
        if (freePlayAfterFlags || zombieSpawnEdge == null) return;

        tickCounter++;
        ServerLevel level = server.overworld();
        int spawnPeriod = Math.max(30, (int) (120 / difficultyMultiplier));

        if (tickCounter % spawnPeriod == 0 && zombiesRemainingInFlag > 0) {
            spawnWaveZombie(level);
            zombiesRemainingInFlag--;
        } else if (tickCounter % 40 == 0 && zombiesRemainingInFlag <= 0) {
            checkWaveClear(level);
        }
    }

    private static void spawnWaveZombie(ServerLevel level) {
        ZombieKind kind = ZombieKind.NORMAL;
        if (currentStage == Stage.DESERT_PVZ2) {
            kind = ZombieKind.MUMMY;
        } else if (infiniteMode && difficultyMultiplier >= 6.0 && level.random.nextInt(3) == 0) {
            kind = ZombieKind.GARGANTUAR;
        } else if (difficultyMultiplier >= 2.0 && level.random.nextInt(4) == 0) {
            kind = ZombieKind.BUCKETHEAD;
        } else if (difficultyMultiplier >= 1.4 && level.random.nextInt(3) == 0) {
            kind = ZombieKind.CONEHEAD;
        }

        BlockPos pos = zombieSpawnEdge.offset(level.random.nextInt(9) - 4, 0, 0);
        PvzZombieEntity zombie = Pvz2Mod.ZOMBIE_ENTITIES.get(kind).create(level, EntitySpawnReason.EVENT);
        if (zombie != null) {
            zombie.setPos(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
            level.addFreshEntity(zombie);
        }
    }

    public static void onZombieKilled(ServerLevel level) {
        checkWaveClear(level);
    }

    private static void checkWaveClear(ServerLevel level) {
        if (zombiesRemainingInFlag > 0 || freePlayAfterFlags || davesDoorPos == null) return;
        int alive = level.getEntitiesOfClass(PvzZombieEntity.class, new AABB(davesDoorPos).inflate(80.0)).size();
        if (alive > 0) return;

        if (currentFlag == 1 && !infiniteMode) {
            currentFlag = 2;
            zombiesRemainingInFlag = (int) Math.round(8 * difficultyMultiplier);
            broadcast(level.getServer(), Component.literal("§e¡Se acerca una gran oleada de zombis! (Bandera 2/2)"));
        } else if (infiniteMode) {
            currentFlag++;
            difficultyMultiplier = Math.min(10.0, difficultyMultiplier + 0.5);
            zombiesRemainingInFlag = (int) Math.round(10 * difficultyMultiplier);
            broadcast(level.getServer(), Component.literal("§c[Infinito - Bandera " + currentFlag + "] §fDificultad: " + String.format("%.1fx", difficultyMultiplier)));
        } else {
            freePlayAfterFlags = true;
            broadcast(level.getServer(), Component.literal("§b¡Nivel completado! Ya puedes plantar libremente. Usa /pvz_menu o /pvz siguiente."));
        }
    }

    private static void broadcast(MinecraftServer server, Component msg) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            p.displayClientMessage(msg, false);
        }
    }
}
