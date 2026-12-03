package place.uberhard.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import place.uberhard.data.CrucibleMappings;
import place.uberhard.reg.UberBlockEntities;

public class cCrucibleBlockEntity extends BlockEntity implements Container {

    public float multiplier = 1.0F;
    public int moltenScore = 0;
    public CrucibleMappings.MetalType metalType;
    private NonNullList<ItemStack> items;

    public cCrucibleBlockEntity(BlockPos pos, BlockState state) {
        super(UberBlockEntities.cCRUCIBLE_BLOCK_ENTITY, pos, state);
        if (state.getBlock() instanceof cCrucibleBlock crucibleBlock) copyDataFromBlock(crucibleBlock);
    }

    public void copyDataFromBlock(cCrucibleBlock block) {
        multiplier = block.getMultipler();
        items = NonNullList.withSize(block.getSlots(), ItemStack.EMPTY);
    }

    public int getNewMoltenScore() {

        if (metalType != null) return 0;

        int score = 0;

        for (ItemStack stack: this.items) {
            if (!stack.isEmpty()) score += metalType.map.getOrDefault(stack.getItem(), 0);
        }
        return score;
    }

    public int getNewMoltenScore(NonNullList<ItemStack> items, ItemStack addedStack, CrucibleMappings.MetalType metalType) {

        int score = 0;

        for (ItemStack stack: items) if (!stack.isEmpty()) score += metalType.map.getOrDefault(stack.getItem(), 0);

        score += metalType.map.getOrDefault(addedStack.getItem(), 0);

        return score;
    }

    // All required methods from the Container interface, basically allows the container to function

    @Override
    public int getContainerSize() {
        return this.getItems().size();
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(final ItemStack itemStack) {
        return Math.min(this.getMaxStackSize(), itemStack.getMaxStackSize());
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    public int nextOpenSlot() {
        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack stack = this.getItem(i);
            if (stack.isEmpty()) return i;
        }
        return -1;
    }

    @Override
    public ItemStack getItem(int slot) {
        return this.getItems().get(slot);
    }

    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.getItems().set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        this.setChanged();
    }

    @Override
    public ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.takeItem(this.getItems(), slot);
        if (!result.isEmpty()) this.setChanged();
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(this.getItems(), slot);
    }

    @Override
    public void clearContent() {
        this.getItems().clear();
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    // For saving and loading the inventory

    @Override
    protected void saveAdditional(final ValueOutput output) {
        ContainerHelper.saveAllItems(output, this.items);
        if (this.metalType != null) output.putString("metal_type", this.metalType.name());
        output.putInt("molten_score", this.moltenScore);
        super.saveAdditional(output);
    }

    @Override
    protected void loadAdditional(final ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.metalType = input.getString("metal_type").map(CrucibleMappings.MetalType::valueOf).orElse(null);
        this.moltenScore = input.getIntOr("molten_score", 0);
    }

    // Additional saving logic to prevent desync between client and server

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
        // moltenScore = getNewMoltenScore();

        if (level == null) return;

        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
    }


}
