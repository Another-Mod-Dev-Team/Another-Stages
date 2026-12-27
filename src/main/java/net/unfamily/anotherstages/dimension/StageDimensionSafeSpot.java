package net.unfamily.anotherstages.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Safe landing near {@code 0,0}: free space, solid floor, away from bedrock floor/ceiling.
 * Same idea as the Utils Portable Dislocator search, reimplemented here so AS does not depend on Utils.
 */
public final class StageDimensionSafeSpot {
    private StageDimensionSafeSpot() {}

    public static Vec3 find(ServerLevel level, ServerPlayer player) {
        BlockPos spawn = level.getSharedSpawnPos();
        if (isSafeStand(level, player, spawn.getX(), spawn.getY(), spawn.getZ())) {
            return new Vec3(spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5);
        }
        int[] offsets = {0, 1, -1, 2, -2, 4, -4, 8, -8};
        for (int dx : offsets) {
            for (int dz : offsets) {
                int x = dx;
                int z = dz;
                int y = findSafeY(level, player, x, z);
                if (y >= 0) {
                    return new Vec3(x + 0.5, y, z + 0.5);
                }
            }
        }
        int fallbackY = Math.max(level.getMinBuildHeight() + 5, Math.min(level.getMaxBuildHeight() - 5, 64));
        return new Vec3(0.5, fallbackY, 0.5);
    }

    private static int findSafeY(ServerLevel level, ServerPlayer player, int x, int z) {
        int minY = Math.max(level.getMinBuildHeight() + 5, safeMinY(level));
        int maxY = Math.min(level.getMaxBuildHeight() - 5, safeMaxY(level));
        minY = Math.max(minY, bedrockFloorY(level) + 1);
        maxY = Math.min(maxY, bedrockCeilingY(level) - 3);
        int startY = Math.max(50, minY);
        int firstValid = -1;
        for (int y = startY; y <= maxY; y++) {
            if (isNearBedrockCeiling(level, y)) {
                continue;
            }
            if (isSafeStand(level, player, x, y, z)) {
                if (firstValid < 0) {
                    firstValid = y;
                }
                if (y + 1 >= level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z)) {
                    return y;
                }
            }
        }
        if (firstValid >= 0) {
            return firstValid;
        }
        for (int y = startY - 1; y >= minY; y--) {
            if (isNearBedrockCeiling(level, y)) {
                continue;
            }
            if (isSafeStand(level, player, x, y, z)) {
                return y;
            }
        }
        return -1;
    }

    private static boolean isSafeStand(ServerLevel level, ServerPlayer player, int x, int y, int z) {
        if (y < level.getMinBuildHeight() + 1 || y > level.getMaxBuildHeight() - 3) {
            return false;
        }
        return isSpaceFree(level, player, x, y, z) && hasValidGround(level, x, y, z);
    }

    private static boolean isSpaceFree(ServerLevel level, ServerPlayer player, int x, int y, int z) {
        int heightBlocks = 2;
        for (int checkY = y; checkY < y + heightBlocks; checkY++) {
            BlockPos pos = new BlockPos(x, checkY, z);
            BlockState state = level.getBlockState(pos);
            if (!state.getCollisionShape(level, pos).isEmpty() || state.is(Blocks.LAVA) || state.is(Blocks.FIRE)) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasValidGround(ServerLevel level, int x, int y, int z) {
        BlockPos below = new BlockPos(x, y - 1, z);
        BlockState state = level.getBlockState(below);
        if (state.is(Blocks.BEDROCK) || state.is(Blocks.LAVA) || state.isAir()) {
            return false;
        }
        return !state.getCollisionShape(level, below).isEmpty();
    }

    private static boolean isNearBedrockCeiling(ServerLevel level, int y) {
        return y >= bedrockCeilingY(level) - 3;
    }

    private static int safeMinY(ServerLevel level) {
        String dim = level.dimension().location().toString();
        return switch (dim) {
            case "minecraft:the_nether" -> 5;
            case "minecraft:the_end" -> 50;
            default -> level.getMinBuildHeight() + 5;
        };
    }

    private static int safeMaxY(ServerLevel level) {
        String dim = level.dimension().location().toString();
        return switch (dim) {
            case "minecraft:the_nether" -> 122;
            default -> level.getMaxBuildHeight() - 5;
        };
    }

    private static int bedrockFloorY(ServerLevel level) {
        String dim = level.dimension().location().toString();
        return switch (dim) {
            case "minecraft:the_nether", "minecraft:the_end" -> 0;
            default -> level.getMinBuildHeight();
        };
    }

    private static int bedrockCeilingY(ServerLevel level) {
        String dim = level.dimension().location().toString();
        return "minecraft:the_nether".equals(dim) ? 127 : level.getMaxBuildHeight();
    }
}
