package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Vanilla;

import chenjunfu2.earlycompat.accessor.PlaceStateAccessor;
import chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs;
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
		method = "Lnet/minecraft/block/AbstractRailBlock;updateBlockState(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Z)Lnet/minecraft/block/BlockState;",
		at = @At("HEAD"),
		cancellable = true
	)
    private void cancelUpdate(World world, BlockPos pos, BlockState state, boolean forceUpdate, CallbackInfoReturnable<BlockState> cir)
	{
		// 检查铁轨不更新配置（直接读 Litematica 配置 + PlaceStateAccessor 标记）
		boolean configNoUpdate = LitematicaEarlyCompatConfigs.EASY_PLACE_RAIL_BLOCK_NO_SHAPE_UPDATE.getBooleanValue();
		boolean placeFlagNoUpdate = false;

		if(state.getBlock().asItem() instanceof PlaceStateAccessor blockItemPlaceStateAccessor)
		{
			placeFlagNoUpdate = blockItemPlaceStateAccessor.earlycompat$isEasyPlaceState()
				&& blockItemPlaceStateAccessor.earlycompat$hasPlaceFlag(PlaceStateAccessor.easyPlaceRailBlockNoShapeUpdate);
		}

		if(configNoUpdate || placeFlagNoUpdate)
		{
			cir.setReturnValue(state);
			cir.cancel();
		}
    }
}
