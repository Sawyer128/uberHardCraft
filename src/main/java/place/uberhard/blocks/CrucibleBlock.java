package place.uberhard.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import place.uberhard.UberHardCraft;
import place.uberhard.data.CrucibleType;

public class CrucibleBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty HOT = BooleanProperty.create("hot");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private final float multipler;
    private final int slots;
    public final CrucibleType type;

    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 7.0, 12.0);

    public static final TagKey<Item> MELTABLE = TagKey.create(Registries.ITEM, UberHardCraft.id("meltable"));

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HOT, WATERLOGGED);
    }

    public CrucibleBlock(float multiplier, Integer slots, CrucibleType type, Properties properties) {
        super(properties.noOcclusion().sound(SoundType.DECORATED_POT).lightLevel(blockState -> blockState.getValue(CrucibleBlock.HOT) ? 5 : 0));
        this.multipler = multiplier;
        this.slots = slots;
        this.type = type;
        this.registerDefaultState(defaultBlockState().setValue(HOT, false).setValue(WATERLOGGED, false));
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CrucibleBlockEntity(pos, state);
    }

    public int getSlots() { return slots; }

    public float getMultipler() {
        return multipler;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

        if (!(world.getBlockEntity(pos) instanceof CrucibleBlockEntity crucibleBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (world.isClientSide()) {
            return InteractionResult.CONSUME;
        }

        ItemStack crucibleItem = crucibleBlockEntity.getTheItem();

        // For the future, it would be cool if you could put different items that turn into the same metal into one crucible

        if (!player.getItemInHand(hand).isEmpty() && stack.is(MELTABLE) && !state.getValue(HOT) && !(crucibleItem.count() == slots) && (crucibleItem.isEmpty() || ItemStack.isSameItemSameComponents(crucibleItem, stack) && crucibleItem.getCount() < crucibleItem.getMaxStackSize())) {

            //UberHardCraft.LOGGER.info("PUT INTO CRUCIBLE slots: " + slots + "   item: " + crucibleItem + "   blockent: " + crucibleBlockEntity);

            ItemStack givenItem = stack.consumeAndReturn(1, player);

            if (crucibleBlockEntity.isEmpty()) {
                crucibleBlockEntity.setTheItem(givenItem);
            } else {
                crucibleItem.grow(1);
            }

            world.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 0.7F + 0.5F);
            crucibleBlockEntity.setChanged();
            world.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            player.swing(hand, SwingAnimation.DEFAULT, true);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
    }


    // Sets the shape and outline shape

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    // Code handling waterlogging and water logic

    @Override
    public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean replacedWater = level.getFluidState(pos).is(Fluids.WATER);
        return this.defaultBlockState()
                .setValue(WATERLOGGED, replacedWater)
                .setValue(HOT, false);
                // Would be cool if it played a quench sound and had effects if its hot
    }

    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (!state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.is(Fluids.WATER)) {
            boolean isHot = state.getValue(HOT);
            if (isHot) {
                if (!level.isClientSide()) {
                    level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);

            }

            level.setBlockAndUpdate(pos, state.setValue(WATERLOGGED, true).setValue(HOT, false));
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected BlockState updateShape(
            final BlockState state,
            final LevelReader level,
            final ScheduledTickAccess ticks,
            final BlockPos pos,
            final Direction directionToNeighbour,
            final BlockPos neighbourPos,
            final BlockState neighbourState,
            final RandomSource random
    ) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
    }

    @Override
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }


}
