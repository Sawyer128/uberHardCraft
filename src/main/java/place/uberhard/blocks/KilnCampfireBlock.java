

package place.uberhard.blocks;


import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemStackWithSlot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;
import place.uberhard.UberHardCraft;
import place.uberhard.data.CrucibleMappings;
import place.uberhard.reg.UberBlocks;
import place.uberhard.reg.UberComponents;
import place.uberhard.reg.UberItems;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.ibm.icu.text.PluralRules.Operand.*;

public class KilnCampfireBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {

    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty BURNSTAGE = IntegerProperty.create("bstage", 0, 4);
    public static final BooleanProperty FILLED = BooleanProperty.create("crucible");

    private static final VoxelShape SHAPE = Block.column(16.0, 0.0, 7.0);
    // private static final VoxelShape SHAPE_VIRTUAL_POST = Block.column(4.0, 0.0, 16.0);

    private int burnTick = 0;
    private int burnGoal = 0;
    private boolean melting = false;
    private boolean melted = false;
    private KilnCampfireBlockEntity emergency;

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
    protected FluidState getFluidState(final BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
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
            level.playSound(null, pos, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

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

                this.emergency = kilnCampfire;
                return InteractionResult.SUCCESS;
            } else if (state.getValue(FILLED) && !itemStack.has(UberComponents.CRUCIBLE_TYPE)) {

                this.emergency = null;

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

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (melting) {
            burnTick++;

            KilnCampfireBlockEntity kilnCampfireBlockEntity = (KilnCampfireBlockEntity) level.getBlockEntity(pos);

            if (burnTick % 201 == 200 && state.getValue(BURNSTAGE) < 4) {
                level.setBlockAndUpdate(pos, state.setValue(BURNSTAGE, state.getValue(BURNSTAGE) + 1));
            }

            try {
                if (burnGoal == 0) {
                    CompoundTag tag = kilnCampfireBlockEntity.collectComponents().get(DataComponents.BLOCK_ENTITY_DATA).copyTagWithoutId();
                    CrucibleMappings.MetalType metalType;
                    try { metalType = CrucibleMappings.MetalType.valueOf(tag.getStringOr("metal_type", "YOLO")); }
                    catch (IllegalArgumentException e) { /*UberHardCraft.LOGGER.error("Error occurred in KilnCampfireBlock.java while reading contained crucible components!", e);*/ this.melting = false; return; }
                    int moltenScore = tag.getIntOr("molten_score", 0);
                    burnGoal = metalType.heatRate*moltenScore;
                }

                if (burnTick >= burnGoal) {
                    kilnCampfireBlockEntity.setComponents(DataComponentMap.builder()
                            .addAll(kilnCampfireBlockEntity.components())
                            .set(DataComponents.BLOCK_STATE, kilnCampfireBlockEntity.components().get(DataComponents.BLOCK_STATE).with(CrucibleBlock.HOT, true))
                            .build());
                    kilnCampfireBlockEntity.setChanged();
                    level.playSound(null, pos, SoundEvents.LAVA_POP, SoundSource.BLOCKS, 1.0F, 1.0F);
                    this.melted = true;
                    burnGoal = 0;
                    burnTick = 0;
                    return;
                }
            }
            catch (NullPointerException e) {
                this.melting = false;
                return;
            }

            level.scheduleTick(pos, this, 0);

        }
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

        if (melted) {
            if (random.nextInt(7) == 0) {
                level.playLocalSound(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        SoundEvents.LAVA_AMBIENT,
                        SoundSource.BLOCKS,
                        0.6F + random.nextFloat() * 0.1F,
                        0.9F + random.nextFloat() * 0.15F,
                        false
                );
            }
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {

        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (level.isClientSide()) return;

        if(state.getValue(LIT) && state.getValue(BURNSTAGE) == 4) {
            level.setBlockAndUpdate(pos, state.setValue(LIT, false));
            level.gameEvent(null, GameEvent.BLOCK_CHANGE, pos);
        }

        if (canMelt(state) && hasColdCrucible((KilnCampfireBlockEntity) level.getBlockEntity(pos))) {
            level.scheduleTick(pos, this, 0);
            this.melting = true;
            this.melted = false;
            return;
        } else if (hasHotCrucible((KilnCampfireBlockEntity) level.getBlockEntity(pos))) {
            this.melted = true;
            this.melting = false;
            return;
        }

        this.melted = false;
        this.melting = false;
    }

    @Override
    protected List<ItemStack> getDrops(final BlockState state, final LootParams.Builder params) {
        if (this.drops.isEmpty()) {
            return Collections.emptyList();
        }

        LootParams lootParams = params.withParameter(LootContextParams.BLOCK_STATE, state).create(LootContextParamSets.BLOCK);
        ServerLevel level = lootParams.getLevel();
        LootTable table = level.getServer().reloadableRegistries().getLootTable(this.drops.get());
        List<ItemStack> drops = table.getRandomItems(lootParams);

        if (state.hasBlockEntity() && this.emergency != null && hasColdCrucible(this.emergency)) {
            BlockState crucible = CrucibleMappings.TYPE_TO_BLOCK.get(emergency.collectComponents().get(UberComponents.CRUCIBLE_TYPE)).defaultBlockState();
            Block.dropResources(crucible, level, emergency.getBlockPos());
            CompoundTag tag = emergency.collectComponents().get(DataComponents.BLOCK_ENTITY_DATA).copyTagWithoutId();
            List<ItemStack> items = new ArrayList<>();

            for (Tag itemTag : tag.getListOrEmpty("Items")) {
                ItemStack.CODEC.parse(NbtOps.INSTANCE, itemTag).result().ifPresent(items::add);
            }

            drops.addAll(items);

        }


        return drops;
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
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos, final CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected BlockState updateShape(final BlockState state, final LevelReader level, final ScheduledTickAccess ticks, final BlockPos pos, final Direction directionToNeighbour, final BlockPos neighbourPos, final BlockState neighbourState, final RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            ticks.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        return super.updateShape(state, level, ticks, pos, directionToNeighbour, neighbourPos, neighbourState, random);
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

    private static boolean hasColdCrucible(KilnCampfireBlockEntity kilnCampfireBlockEntity) {
        if (kilnCampfireBlockEntity.components().has(DataComponents.BLOCK_STATE)) {
            Boolean hot;
            try {
                hot = kilnCampfireBlockEntity.components().get(DataComponents.BLOCK_STATE).get(CrucibleBlock.HOT);
            } catch (NullPointerException e) {
                return false;
            }
            return hot == Boolean.FALSE;
        }
        return false;
    }

    private static boolean hasHotCrucible(KilnCampfireBlockEntity kilnCampfireBlockEntity) {
        if (kilnCampfireBlockEntity.components().has(DataComponents.BLOCK_STATE)) {
            Boolean hot;
            try {
                hot = kilnCampfireBlockEntity.components().get(DataComponents.BLOCK_STATE).get(CrucibleBlock.HOT);
            } catch (NullPointerException e) {
                return false;
            }
            return hot == Boolean.TRUE;
        }
        return false;
    }

    private static boolean canMelt(BlockState state) {
        return state.getValue(LIT) && state.getValue(BURNSTAGE) < 4;
    }

    /*public static boolean canLight(final BlockState state) {

        return state.is(UberBlocks.KILN_CAMPFIRE) && state.hasProperty(WATERLOGGED) && state.hasProperty(LIT) && !state.getValue(WATERLOGGED) && !state.getValue(LIT);
    }

    public static boolean canLight(final BlockState state) {
        return state.is(BlockTags.CAMPFIRES, s -> s.hasProperty(WATERLOGGED) && s.hasProperty(LIT)) && !state.getValue(WATERLOGGED) && !state.getValue(LIT);
    }*/

    /*
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        UberHardCraft.LOGGER.info("yo " + level.getBlockEntity(pos).components().stream()
                .map(component -> component.type() + " = " + component.value())
                .collect(Collectors.joining("\n")));
        return InteractionResult.PASS;
    }
    */


}
