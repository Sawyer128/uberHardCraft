package place.uberhard.reg;

import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import place.uberhard.UberHardCraft;

public class UberBlockItemIds {

    private static BlockItemId create(String name) {
        Identifier id = UberHardCraft.id(name);
        return BlockItemId.create(id, id);
    }


    public static BlockItemId ADOBE = create("adobe");

    public static BlockItemId KILN_CAMPFIRE = create("kiln_campfire");
    public static BlockItemId CERAMIC_CRUCIBLE = create("ceramic_crucible");
    public static BlockItemId ADOBE_CRUCIBLE = create("adobe_crucible");

    public static void init() {}

}
