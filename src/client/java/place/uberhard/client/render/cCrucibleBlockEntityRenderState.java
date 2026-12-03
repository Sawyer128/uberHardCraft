package place.uberhard.client.render;

import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import place.uberhard.data.CrucibleMappings;

import java.util.List;
import java.util.Map;

public class cCrucibleBlockEntityRenderState extends BlockEntityRenderState {
    private NonNullList<ItemStack> items = NonNullList.withSize(5, ItemStack.EMPTY);
    private int seed = 0;
    private boolean hot = false;

    public Level level;
    public CrucibleMappings.MetalType metalType;
    public int moltenScore;

    public NonNullList<ItemStack> getItems() { return this.items; }

    public void setItems(NonNullList<ItemStack> items) { this.items = items; }

    public boolean getHot() { return this.hot; }

    public void setHot(boolean hot) { this.hot = hot; }

    public int getSeed() { return this.seed; }

    public void setSeed(int seed) { this.seed = seed; }

    public static final Map<CrucibleMappings.MetalType, List<Integer>> LIQUID_ORE_COLORS = Map.of(
            CrucibleMappings.MetalType.Iron, List.of(232, 185, 139, 255),
            CrucibleMappings.MetalType.Copper, List.of(240, 120, 50, 255)
    );

}
