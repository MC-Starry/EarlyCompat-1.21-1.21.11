package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Vanilla;

import chenjunfu2.earlycompat.EarlyCompat;
import chenjunfu2.earlycompat.accessor.PlaceStateAccessor;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractRailBlock.class)
public abstract class AbstractRailBlockMixin_VanillaProtocolCompat
{
	@Inject
	(
		method = "updateBlockState(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)Lnet/minecraft/block/BlockState;",
		at = @At("HEAD"),
		cancellable = true
	)
	private void cancelUpdate(World world, BlockPos pos, BlockState state, boolean forceUpdate, CallbackInfoReturnable<BlockState> cir)
	{
		if(!EarlyCompat.EASY_PLACE_RAIL_NO_UPDATE) return;

		// Check if easy place is currently active via the static thread-local flag
		if(state.getBlock().asItem() instanceof PlaceStateAccessor pa && pa.earlycompat$isEasyPlaceState())
		{
			EarlyCompat.LOGGER.info("[RailMixin] EasyPlace active, blocking rail update at {}", pos);
			cir.setReturnValue(state);
			cir.cancel();
		}
	}
}
