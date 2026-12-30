package dev.twentyseven.client.render;

import net.minecraft.block.Block;
import net.minecraft.registry.Registries;

public final class XrayState {
    private static volatile boolean enabled;
    private XrayState() { }
    public static boolean enabled() { return enabled; }
    public static void setEnabled(boolean value) { enabled = value; }

    public static boolean isOre(Block block) {
        String id = Registries.BLOCK.getId(block).getPath();
        return id.endsWith("_ore") || id.equals("ancient_debris")
                || id.equals("raw_iron_block") || id.equals("raw_gold_block")
                || id.equals("raw_copper_block") || id.equals("amethyst_block");
    }
}
