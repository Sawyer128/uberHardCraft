

package place.uberhard.blocks;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import place.uberhard.UberHardCraft;
import place.uberhard.reg.UberBlocks;
import place.uberhard.reg.UberComponents;
import place.uberhard.reg.UberItems;

import java.util.stream.Collectors;

public class KilnCampfireBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty BURNSTAGE = IntegerProperty.create("bstage", 0, 4);
    public static final BooleanProperty FILLED = BooleanProperty.create("crucible");

    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 7.0);
    private static final VoxelShape SHAPE_VIRTUAL_POST = Block.column(4.0, 0.0, 16.0);

    public KilnCampfireBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(LIT, false).setValue(BURNSTAGE, 0).setValue(FILLED, false).setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, LIT, BURNSTAGE, FILLED, WATERLOGGED);
    }


    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KilnCampfireBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useItemOn(
            final ItemStack itemStack,
            final BlockState state,
            final Level level,
            final BlockPos pos,
            final Player player,
            final InteractionHand hand,
            final BlockHitResult hitResult
    ) {
        if (itemStack.is(ItemTags.DOUSES_CAMPFIRES) && state.getValue(LIT)) {
            if (!level.isClientSide()) {
                level.levelEvent(null, 1009, pos, 0);
            }

            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            level.setBlockAndUpdate(pos, state.setValue(LIT, false));
            itemStack.hurtAndBreak(1, player, hand.asEquipmentSlot());
            return InteractionResult.SUCCESS;
        } else if (itemStack.is(ItemTags.LOGS_THAT_BURN) && state.getValue(BURNSTAGE) > 0) {
            level.setBlockAndUpdate(pos, state.setValue(BURNSTAGE, state.getValue(BURNSTAGE) - 1));
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
            itemStack.consume(1, player);
            return InteractionResult.SUCCESS;
        } else if (itemStack.is(UberItems.TONGS) && level.getBlockEntity(pos) instanceof KilnCampfireBlockEntity kilnCampfire) {
            if (!state.getValue(FILLED) && itemStack.has(UberComponents.CRUCIBLE_TYPE)) {

                DataComponentMap components = DataComponentMap.builder()
                        .set(UberComponents.CRUCIBLE_TYPE, itemStack.get(UberComponents.CRUCIBLE_TYPE))
                        .set(DataComponents.BLOCK_STATE, itemStack.get(DataComponents.BLOCK_STATE))
                        .set(DataComponents.BLOCK_ENTITY_DATA, itemStack.get(DataComponents.BLOCK_ENTITY_DATA))
                        .build();
                kilnCampfire.setComponents(components);

                itemStack.remove(UberComponents.CRUCIBLE_TYPE);
                itemStack.remove(DataComponents.BLOCK_STATE);
                itemStack.remove(DataComponents.BLOCK_ENTITY_DATA);
                itemStack.hurtAndBreak(1, player, EquipmentSlot.MAINHAND);

                kilnCampfire.setChanged();

                level.setBlockAndUpdate(pos, state.setValue(FILLED, true));
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.0F);

                return InteractionResult.SUCCESS;
            } else if (state.getValue(FILLED) && !itemStack.has(UberComponents.CRUCIBLE_TYPE)) {
                itemStack.applyComponents(kilnCampfire.components());

                kilnCampfire.setComponents(DataComponentMap.EMPTY);
                kilnCampfire.setChanged();

                level.setBlockAndUpdate(pos, state.setValue(FILLED, false));
                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
                level.playSound(null, pos, SoundEvents.DECORATED_POT_INSERT, SoundSource.BLOCKS, 1.0F, 1.0F);

                return InteractionResult.SUCCESS;
            } else {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
        }
        else {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
    }

    /*
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        UberHardCraft.LOGGER.info("yo " + level.getBlockEntity(pos).components().stream()
                .map(component -> component.type() + " = " + component.value())
                .collect(Collectors.joining("\n")));
        return InteractionResult.PASS;
    }
    */

    @Override
    public @Nullable BlockState getStateForPlacement(final BlockPlaceContext context) {
        LevelAccessor level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean replacedWater = level.getFluidState(pos).is(Fluids.WATER);
        return this.defaultBlockState()
                .setValue(WATERLOGGED, replacedWater)
                .setValue(LIT, false)
                .setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public void animateTick(final BlockState state, final Level level, final BlockPos pos, final RandomSource random) {
        if (state.getValue(LIT)) {
            if (random.nextInt(10) == 0) {
                level.playLocalSound(
                        pos.getX() + 0.5,
                        pos.getY() + 0.5,
                        pos.getZ() + 0.5,
                        SoundEvents.CAMPFIRE_CRACKLE,
                        SoundSource.BLOCKS,
                        0.5F + random.nextFloat(),
                        random.nextFloat() * 0.7F + 0.6F,
                        false
                );
            }

            if (random.nextInt(5) == 0) {
                for (int i = 0; i < random.nextInt(1) + 1; i++) {
                    level.addParticle(ParticleTypes.LAVA, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, random.nextFloat() / 2.0F, 5.0E-5, random.nextFloat() / 2.0F);
                }
            }

            for (int q = 0; q < random.nextInt(2) + 2; q++) {
                level.addAlwaysVisibleParticle(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        true,
                        pos.getX() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                        pos.getY() + random.nextDouble() + random.nextDouble(),
                        pos.getZ() + 0.5 + random.nextDouble() / 3.0 * (random.nextBoolean() ? 1 : -1),
                        0.0,
                        0.07,
                        0.0
                );
            }
        }
    }

    @Override
    public boolean placeLiquid(final LevelAccessor level, final BlockPos pos, final BlockState state, final FluidState fluidState) {
        if (!state.getValue(BlockStateProperties.WATERLOGGED) && fluidState.is(Fluids.WATER)) {
            boolean isLit = state.getValue(LIT);
            if (isLit) {
                if (!level.isClientSide()) {
                    level.playSound(null, pos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 1.0F, 1.0F);
                }

                level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);

            }

            level.setBlockAndUpdate(pos, state.setValue(WATERLOGGED, true).setValue(LIT, false));
            level.scheduleTick(pos, fluidState.getType(), fluidState.getType().getTickDelay(level));
            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void onProjectileHit(final Level level, final BlockState state, final BlockHitResult blockHit, final Projectile projectile) {
        BlockPos pos = blockHit.getBlockPos();
        if (level instanceof ServerLevel serverLevel
                && projectile.isOnFire()
                && projectile.mayInteract(serverLevel, pos)
                && !state.getValue(LIT)
                && !state.getValue(WATERLOGGED)) {
            level.setBlock(pos, state.setValue(BlockStateProperties.LIT, true), 11);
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
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {

        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (level.isClientSide()) return;

        if(state.getValue(LIT) && state.getValue(BURNSTAGE) == 4) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, false));
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }
    }

    /*public static boolean canLight(final BlockState state) {

        return state.is(UberBlocks.KILN_CAMPFIRE) && state.hasProperty(WATERLOGGED) && state.hasProperty(LIT) && !state.getValue(WATERLOGGED) && !state.getValue(LIT);
    }

    public static boolean canLight(final BlockState state) {
        return state.is(BlockTags.CAMPFIRES, s -> s.hasProperty(WATERLOGGED) && s.hasProperty(LIT)) && !state.getValue(WATERLOGGED) && !state.getValue(LIT);
    }*/


}
