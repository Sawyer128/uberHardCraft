package place.uberhard.mixins;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.item.crafting.RecipePropertySet;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import place.uberhard.UberHardCraft;
import place.uberhard.blocks.KilnCampfireBlock;
import place.uberhard.reg.UberBlocks;
import place.uberhard.reg.UberItems;

@Mixin(CampfireBlock.class)
public class CampfireMixin {
	@Inject(at = @At("HEAD"), method = "useItemOn", cancellable = true)
	private void useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {

		if (level.getBlockEntity(pos) instanceof CampfireBlockEntity campfire) {
			ItemStack itemInHand = player.getItemInHand(hand);
			if (itemInHand.is(UberItems.ADOBE_KILN)) {
				if (level instanceof ServerLevel serverLevel /*&& campfire.getItems().stream().allMatch(ItemStack::isEmpty)*/) {
					player.awardStat(Stats.INTERACT_WITH_CAMPFIRE);
					level.setBlockAndUpdate(pos, UberBlocks.KILN_CAMPFIRE.defaultBlockState()
							.setValue(KilnCampfireBlock.WATERLOGGED, state.getValue(CampfireBlock.WATERLOGGED))
							.setValue(KilnCampfireBlock.LIT, state.getValue(CampfireBlock.LIT))
							.setValue(KilnCampfireBlock.FACING, state.getValue(CampfireBlock.FACING)));
					itemStack.consume(1, player);
					level.playSound(null, pos, SoundEvents.DECORATED_POT_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
					cir.setReturnValue(InteractionResult.SUCCESS_SERVER);
				} else {
					cir.setReturnValue(InteractionResult.CONSUME);
				}
			}
		}
	}
}
