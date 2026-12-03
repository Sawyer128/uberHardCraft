package place.uberhard.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Map;

public class CrucibleBlockEntityRenderState extends BlockEntityRenderState {
    private ItemStack item = new ItemStack(Items.AIR);
    private ItemStackRenderState itemState = new ItemStackRenderState();
    private int slots = 5;
    private boolean hot = false;

    public ItemStack getItem() { return this.item; }

    public void setItem(ItemStack item) { this.item = item; }

    public ItemStackRenderState getItemState() { return this.itemState; }

    public void setItemState(ItemStackRenderState itemState) { this.itemState = itemState; }

    public boolean getHot() { return this.hot; }

    public void setHot(boolean hot) { this.hot = hot; }

    public int getSlots() { return this.slots; }

    public void setSlots(int slots) { this.slots = slots; }

    public static final Map<Item, List<Integer>> LIQUID_ORE_COLORS = Map.of(
            Items.RAW_IRON, List.of(232, 185, 139, 255),
            Items.RAW_COPPER, List.of(240, 120, 50, 255)
    );

}
