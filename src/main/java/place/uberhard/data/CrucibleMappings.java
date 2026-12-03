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
        Iron(CrucibleMappings.IRON_MELTABLES),
        Copper(CrucibleMappings.COPPER_MELTABLES);

        public final Map<Item, Integer> map;

        MetalType(Map<Item, Integer> map) {
            this.map = map;
        }

        public MetalType typeOf(Map<Item, Integer> map) {
            for (MetalType type: MetalType.values()) {
                if (type.map == map) return type;
            }
            return null;
        }


    }


}
