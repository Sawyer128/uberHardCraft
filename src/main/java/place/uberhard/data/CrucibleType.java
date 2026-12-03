package place.uberhard.data;

import com.mojang.serialization.Codec;
import net.minecraft.world.level.block.Block;
import place.uberhard.reg.UberBlocks;

import java.util.Map;


public enum CrucibleType {
    ADOBE,
    CERAMIC;

    public static final Codec<CrucibleType> CODEC =
            Codec.STRING.xmap(
                    name -> CrucibleType.valueOf(name.toUpperCase()),
                    type -> type.name().toLowerCase()
            );
}
