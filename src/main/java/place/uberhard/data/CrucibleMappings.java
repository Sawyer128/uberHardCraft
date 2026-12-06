package place.uberhard.data;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import place.uberhard.reg.UberBlocks;

import java.util.List;
import java.util.Map;

public class CrucibleMappings {

    public static final Map<CrucibleType, Block> TYPE_TO_BLOCK = Map.of(
            CrucibleType.ADOBE, UberBlocks.ADOBE_CRUCIBLE,
            CrucibleType.CERAMIC, UberBlocks.CERAMIC_CRUCIBLE
    );

    public static final Map<Item, Integer> IRON_MELTABLES = Map.of(
            Items.RAW_IRON, 1,
            Items.IRON_NUGGET, 2,
            Items.IRON_BLOCK, 10
    );

    public static final Map<Item, Integer> COPPER_MELTABLES = Map.of(
            Items.RAW_COPPER, 1,
            Items.COPPER_NUGGET, 2
    );

    // public static List<Map<Item, Integer>> MELTABLES = List.of(IRON_MELTABLES, COPPER_MELTABLES);

    public enum MetalType {
        Iron(CrucibleMappings.IRON_MELTABLES, 200, 3),
        Copper(CrucibleMappings.COPPER_MELTABLES, 40, 1);

        public final Map<Item, Integer> map;

        public final int heatRate; // ticks needed to melt 1 point (1 raw)
        public final int meltingPoint; // 1 = 1 campfires worth of heat

        // for now its 1 second per campfire (and campfires only way to heat so always the same value.)

        MetalType(Map<Item, Integer> map, int heatRate, int meltingPoint) { this.map = map; this.heatRate = heatRate; this.meltingPoint = meltingPoint; }


    }


}
