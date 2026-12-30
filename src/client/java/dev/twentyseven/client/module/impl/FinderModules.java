package dev.twentyseven.client.module.impl;

import dev.twentyseven.client.module.ClientModule;
import dev.twentyseven.client.module.ModuleCategory;
import dev.twentyseven.client.module.ModuleSetting;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.Heightmap;
import java.util.ArrayList;
import java.util.List;

public final class FinderModules {
    private FinderModules() { }

    public static final class BaseFinder extends ClientModule {
        private final List<BlockPos> findings = new ArrayList<>();
        private int delay;
        private final ModuleSetting scanDelay = addSetting(ModuleSetting.number("scan-delay", "Scan interval (ticks)", 20, 5, 100, 5));
        private final ModuleSetting distance = addSetting(ModuleSetting.number("distance", "Scan distance", 96, 16, 192, 8));
        public BaseFinder() {
            super("base-finder", "Base Finder", "Finds loaded storage blocks buried below the local surface and lists their coordinates.", ModuleCategory.WORLD);
        }
        public List<BlockPos> findings() { return List.copyOf(findings); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !(c.world instanceof ClientWorld world) || ++delay < scanDelay.numberValue()) return;
            delay = 0;
            findings.clear();
            for (var entity : world.getBlockEntities()) {
                BlockPos pos = entity.getPos();
                BlockState state = entity.getCachedState();
                if (!storage(state)) continue;
                int surface = world.getTopY(Heightmap.Type.MOTION_BLOCKING, pos.getX(), pos.getZ());
                if (pos.getY() >= surface - 2) continue;
                BlockPos above = pos.up();
                if (!world.getBlockState(above).isSolidBlock(world, above)) continue;
                if (c.player.squaredDistanceTo(pos.toCenterPos()) > distance.numberValue() * distance.numberValue()) continue;
                findings.add(pos.toImmutable());
                if (findings.size() >= 24) break;
            }
        }
        private boolean storage(BlockState s) {
            return s.isOf(Blocks.CHEST) || s.isOf(Blocks.TRAPPED_CHEST) || s.isOf(Blocks.BARREL)
                    || s.isOf(Blocks.ENDER_CHEST) || s.isOf(Blocks.FURNACE) || s.isOf(Blocks.BLAST_FURNACE)
                    || s.isOf(Blocks.SMOKER) || s.isOf(Blocks.HOPPER) || s.isOf(Blocks.DISPENSER)
                    || s.isOf(Blocks.DROPPER) || s.getBlock() instanceof ShulkerBoxBlock;
        }
    }

    public static final class ChunkFinder extends ClientModule {
        private final List<BlockPos> findings = new ArrayList<>();
        private int delay;
        private final ModuleSetting scanDelay = addSetting(ModuleSetting.number("scan-delay", "Scan interval (ticks)", 40, 10, 200, 10));
        private final ModuleSetting radius = addSetting(ModuleSetting.number("radius", "Scan radius", 16, 4, 48, 2));
        public ChunkFinder() {
            super("chunk-finder", "Chunk Finder", "Samples surface layers for player-built structures in nearby terrain.", ModuleCategory.WORLD);
        }
        public List<BlockPos> findings() { return List.copyOf(findings); }
        @Override public void tick(MinecraftClient c) {
            if (c.player == null || !(c.world instanceof ClientWorld world) || ++delay < scanDelay.numberValue()) return;
            delay = 0;
            findings.clear();
            int cx = c.player.getBlockX(), cz = c.player.getBlockZ();
            int r = (int) radius.numberValue();
            BlockPos.Mutable cursor = new BlockPos.Mutable();
            for (int x = cx - r; x <= cx + r; x += 2) {
                for (int z = cz - r; z <= cz + r; z += 2) {
                    int surface = world.getTopY(Heightmap.Type.MOTION_BLOCKING, x, z) - 1;
                    for (int y = surface; y >= surface - 3; y--) {
                        cursor.set(x, y, z);
                        if (structure(world.getBlockState(cursor))) {
                            findings.add(cursor.toImmutable());
                            break;
                        }
                    }
                    if (findings.size() >= 30) return;
                }
            }
        }
        private boolean structure(BlockState s) {
            if (s.isOf(Blocks.CHEST) || s.isOf(Blocks.TRAPPED_CHEST) || s.isOf(Blocks.BARREL)
                    || s.isOf(Blocks.CRAFTING_TABLE) || s.isOf(Blocks.FURNACE) || s.isOf(Blocks.BLAST_FURNACE)
                    || s.isOf(Blocks.SMOKER) || s.isOf(Blocks.ANVIL) || s.isOf(Blocks.ENCHANTING_TABLE)
                    || s.isOf(Blocks.BREWING_STAND)) return true;
            String key = s.getBlock().getTranslationKey();
            return key.endsWith("_planks") || key.endsWith("_glass") || key.endsWith("_glass_pane")
                    || key.endsWith("_bed") || key.endsWith("_door") || key.endsWith("_trapdoor")
                    || key.endsWith("_banner") || key.endsWith("_sign");
        }
    }
}
