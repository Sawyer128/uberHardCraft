package place.uberhard.items;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import place.uberhard.blocks.CrucibleBlock;
import place.uberhard.blocks.CrucibleBlockEntity;
import place.uberhard.blocks.cCrucibleBlock;
import place.uberhard.blocks.cCrucibleBlockEntity;
import place.uberhard.data.CrucibleMappings;
import place.uberhard.data.CrucibleType;
import place.uberhard.reg.UberComponents;

import javax.xml.crypto.Data;
import java.util.HashMap;
import java.util.Map;

public class TongsItem extends Item {

    public TongsItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {

        Level level = context.getLevel();

        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }

        BlockPos pos = context.getClickedPos();
        BlockPos lookPos = context.getClickedPos().relative(context.getClickedFace());
        BlockState state = level.getBlockState(pos);
        ItemStack itemStack = context.getItemInHand();
        LivingEntity owner = context.getPlayer();

        if (itemStack.has(UberComponents.CRUCIBLE_TYPE) && level.getBlockState(lookPos).isAir()) {

            CrucibleType type = itemStack.get(UberComponents.CRUCIBLE_TYPE);

            /*
            if ((targetState.is(UberBlocks.MOLD_AXEHEAD) || targetState.is(UberBlocks.MOLD_PICKHEAD) || targetState.is(UberBlocks.MOLD_SHOVELHEAD)) && data.liquid()) {

                itemStack.remove(UberComponents.CRUCIBLE_DATA);

                level.setBlockAndUpdate(pos, level.getBlockState(pos).setValue(MoldBlock.ORE, data.ore()));

                itemStack.set(UberComponents.CRUCIBLE_DATA, new CrucibleData(false, 0, Ore.air));

                level.playSound(null, pos, SoundEvents.LAVA_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);

            }
             */

            BlockItemStateProperties properties = itemStack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY);
            BlockState newState = properties.apply(CrucibleMappings.TYPE_TO_BLOCK.get(type).defaultBlockState());

            if (!level.setBlock(lookPos, newState, 3)) return InteractionResult.PASS;

            if (level.getBlockEntity(lookPos) instanceof cCrucibleBlockEntity crucible) {
                TypedEntityData<BlockEntityType<?>> data = itemStack.get(DataComponents.BLOCK_ENTITY_DATA);

                if (data != null) {
                    data.loadInto(crucible, level.registryAccess());
                }
            }

            itemStack.remove(UberComponents.CRUCIBLE_TYPE);
            itemStack.remove(DataComponents.BLOCK_STATE);
            itemStack.remove(DataComponents.BLOCK_ENTITY_DATA);

            level.playSound(null, lookPos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

            itemStack.hurtAndBreak(1, owner, EquipmentSlot.MAINHAND);

        } else if (!itemStack.has(UberComponents.CRUCIBLE_TYPE)){

            if (state.getBlock() instanceof cCrucibleBlock crucibleBlock && level.getBlockEntity(pos) instanceof cCrucibleBlockEntity crucibleEntity) {

                itemStack.set(UberComponents.CRUCIBLE_TYPE, crucibleBlock.type);

                BlockItemStateProperties blockStateData = BlockItemStateProperties.EMPTY;

                for (Property<?> property : state.getProperties()) {
                    blockStateData = addProperty(blockStateData, property, state);
                }

                itemStack.set(DataComponents.BLOCK_STATE, blockStateData);
                itemStack.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(crucibleEntity.getType(), crucibleEntity.saveWithoutMetadata(level.registryAccess())));

                crucibleEntity.clearContent();
                level.destroyBlock(pos, false);

            } else return InteractionResult.PASS;

        }

        return InteractionResult.SUCCESS;
    }

    private static <T extends Comparable<T>> BlockItemStateProperties addProperty(
            BlockItemStateProperties properties,
            Property<T> property,
            BlockState state
    ) {
        return properties.with(property, state);
    }

}
