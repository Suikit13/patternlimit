package com.suikito.patternlimit;

import appeng.helpers.patternprovider.PatternContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Server-side helper: lists AE2 pattern containers (PatternContainer block entities) around a position.
 * Used by /aepattern scan and by the warning shown when the limit is lowered below existing containers.
 */
public final class PatternLimitScanner {
    public record ContainerInfo(String name, BlockPos pos, int count) {
    }

    private PatternLimitScanner() {
    }

    /**
     * Scans loaded chunks intersecting a cube of the given radius around center and returns every
     * PatternContainer block entity whose position is within the radius (3D distance), sorted by
     * pattern count descending then name/position. Containers with zero patterns are included.
     */
    public static List<ContainerInfo> scan(ServerLevel level, BlockPos center, int radius) {
        List<ContainerInfo> result = new ArrayList<>();
        if (level == null || center == null || radius <= 0) {
            return result;
        }
        int minChunkX = (center.getX() - radius) >> 4;
        int maxChunkX = (center.getX() + radius) >> 4;
        int minChunkZ = (center.getZ() - radius) >> 4;
        int maxChunkZ = (center.getZ() + radius) >> 4;
        double radiusSquared = (double) radius * radius;
        ServerChunkCache chunkCache = level.getChunkSource();

        for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                LevelChunk chunk = chunkCache.getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : List.copyOf(chunk.getBlockEntities().values())) {
                    if (!(blockEntity instanceof PatternContainer container)) {
                        continue;
                    }
                    BlockPos pos = blockEntity.getBlockPos();
                    double dx = pos.getX() - center.getX();
                    double dy = pos.getY() - center.getY();
                    double dz = pos.getZ() - center.getZ();
                    if (dx * dx + dy * dy + dz * dz > radiusSquared) {
                        continue;
                    }
                    int count = PatternLimitUtil.countPatterns(container.getTerminalPatternInventory());
                    result.add(new ContainerInfo(PatternLimitUtil.containerName(container), pos.immutable(), count));
                }
            }
        }
        result.sort(Comparator.comparingInt(ContainerInfo::count).reversed()
                .thenComparing(ContainerInfo::name)
                .thenComparing(ContainerInfo::pos));
        return result;
    }
}
