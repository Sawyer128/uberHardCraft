package place.uberhard.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import place.uberhard.UberHardCraft;
import place.uberhard.data.CrucibleMappings;
import place.uberhard.data.CrucibleType;

public class CrucibleBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty HOT = BooleanProperty.create("hot");
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private final float multipler;
    private final int slots;
    public final CrucibleType type;

    private static final VoxelShape SHAPE = Block.box(4.0, 0.0, 4.0, 12.0, 7.0, 12.0);

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HOT, WATERLOGGED);
    }

    public CrucibleBlock(float multiplier, Integer slots, CrucibleType type, BlockBehaviour.Properties properties) {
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

    public int getSlots() {
        return slots;
    }

    public float getMultipler() {
        return multipler;
    }

    // Works with block entity to store items when interacting

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

        if (!(world.getBlockEntity(pos) instanceof CrucibleBlockEntity crucibleBlockEntity) || state.getValue(CrucibleBlock.HOT)) return InteractionResult.PASS;

        if (crucibleBlockEntity.isEmpty() && crucibleBlockEntity.metalType == null) {
            for (CrucibleMappings.MetalType type: CrucibleMappings.MetalType.values()) {
                if (type.map.containsKey(stack.getItem())) {
                    if (world.isClientSide()) return InteractionResult.CONSUME;
                    else {
                        crucibleBlockEntity.metalType = type;
                        return insertItemAndReturn(crucibleBlockEntity, 0, stack, world, player, pos);
                    }
                }
            }
        } else {
            int slot = crucibleBlockEntity.nextOpenSlot();
            if (crucibleBlockEntity.metalType.map.containsKey(stack.getItem()) && slot >= 0) {
                if (world.isClientSide()) return InteractionResult.CONSUME;
                else {
                    return insertItemAndReturn(crucibleBlockEntity, slot, stack, world, player, pos);
                }
            }
        }
        return InteractionResult.PASS;
    }

    private InteractionResult.Success insertItemAndReturn(CrucibleBlockEntity crucibleBlockEntity, int slot, ItemStack stack, Level level, Player player, BlockPos pos) {

        ItemStack singleStack = stack.consumeAndReturn(1, player);

        crucibleBlockEntity.setItem(slot, singleStack);
        level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 0.7F + 0.5F);
        crucibleBlockEntity.moltenScore = crucibleBlockEntity.getNewMoltenScore(crucibleBlockEntity.getItems(), singleStack, crucibleBlockEntity.metalType);
        crucibleBlockEntity.setChanged();
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);

        return InteractionResult.SUCCESS_SERVER;
    }

    // Sets the shape and outline shape

    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    // Methods to handle waterlogging

    @Override
    public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean replacedWater = level.getFluidState(pos).is(Fluids.WATER);
        return this.defaultBlockState()
                .setValue(WATERLOGGED, replacedWater)
                .setValue(HOT, false);
        // Cool if it played a quench sound with smoke particles if it's hot but replacing water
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

    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue(HOT) && level.getBlockEntity(pos) instanceof CrucibleBlockEntity crucibleBlockEntity && !crucibleBlockEntity.isEmpty()) {

            if (random.nextInt(50) == 0) {
                double xx = pos.getX() + 0.5;
                double yy = pos.getY() + 0.5;
                double zz = pos.getZ() + 0.5;
                level.addParticle(ParticleTypes.LAVA, xx, yy, zz, 0.0, 0.0, 0.0);
                level.playLocalSound(xx, yy, zz, SoundEvents.LAVA_POP, SoundSource.AMBIENT, 0.1F + random.nextFloat() * 0.1F, 0.9F + random.nextFloat() * 0.15F, false);
            }

            if (random.nextInt(100) == 0) {
                level.playLocalSound(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        SoundEvents.LAVA_AMBIENT,
                        SoundSource.BLOCKS,
                        0.1F + random.nextFloat() * 0.05F,
                        1.0F + random.nextFloat() * 0.15F,
                        false
                );
            }
        }
    }

}
