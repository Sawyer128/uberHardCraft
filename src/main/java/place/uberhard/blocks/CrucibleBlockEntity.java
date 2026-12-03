package place.uberhard.blocks;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.PotDecorations;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.ticks.ContainerSingleItem;
import place.uberhard.UberHardCraft;
import place.uberhard.reg.UberBlockEntities;

public class CrucibleBlockEntity extends BlockEntity implements ContainerSingleItem.BlockContainerSingleItem {

    private ItemStack item = ItemStack.EMPTY;
    public int slots = 0;
    public float multiplier = 1.0F;

    public CrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(UberBlockEntities.CRUCIBLE_BLOCK_ENTITY, pos, state);

        if (state.getBlock() instanceof CrucibleBlock crucibleBlock) copyDataFromBlock(crucibleBlock);

    }

    public void copyDataFromBlock(CrucibleBlock block) {
        slots = block.getSlots();
        multiplier = block.getMultipler();
    }

    @Override
    public BlockEntity getContainerBlockEntity() { return this; }

    @Override
    public ItemStack getTheItem() {
        //UberHardCraft.LOGGER.info("getting item " + this.item);
        return this.item;
    }

    @Override
    public void setTheItem(ItemStack item) { this.item = item; }

    // For saving and loading the itemStack when leaving the game

    @Override
    protected void saveAdditional(final ValueOutput output) {
        super.saveAdditional(output);
        if (!this.item.isEmpty()) {
            output.store("item", ItemStack.CODEC, this.item);
        }
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        this.item = input.read("item", ItemStack.CODEC).orElse(ItemStack.EMPTY);
        //UberHardCraft.LOGGER.info("LOADING " + this.item);
    }

    // additional saving logic

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void setChanged() {
        super.setChanged();

        if (level == null) return;

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }

}
