package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Vanilla;

import chenjunfu2.earlycompat.EarlyCompat;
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
		// WorldUtilsMixin sets IS_EASY_PLACING = true on client thread before interactBlock
		// Server thread reads it here — works in single-player integrated server
		if(EarlyCompat.EASY_PLACE_RAIL_NO_UPDATE && EarlyCompat.IS_EASY_PLACING)
		{
			EarlyCompat.IS_EASY_PLACING = false; // one-shot, reset after first use
			EarlyCompat.LOGGER.info("[RailMixin] EasyPlace active, blocking rail update at {}", pos);
			cir.setReturnValue(state);
			cir.cancel();
		}
	}
}
