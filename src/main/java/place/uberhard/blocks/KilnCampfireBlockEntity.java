package place.uberhard.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import place.uberhard.reg.UberBlockEntities;

public class KilnCampfireBlockEntity extends BlockEntity implements Clearable {

    public KilnCampfireBlockEntity(BlockPos pos, BlockState state) {
        super(UberBlockEntities.KILN_CAMPFIRE_BLOCK_ENTITY, pos, state);
    }

    @Override
    public void clearContent() {

    }

    /*

    @Override
    public void setChanged() {
        super.setChanged();

        if (level == null) return;

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
    }

    */

}
