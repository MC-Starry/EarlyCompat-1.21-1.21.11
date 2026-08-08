package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Litematica;

import chenjunfu2.earlycompat.EarlyCompat;
import chenjunfu2.earlycompat.accessor.VerticallyAttachableBlockItemAccessor;
import chenjunfu2.earlycompat.network.EarlyCompatS2ClientHandler;
import chenjunfu2.earlycompat.util.BlockPlacer;
import chenjunfu2.earlycompat.util.BlockProtocolStateAdapter;
import chenjunfu2.earlycompat.util.ItemStackProtocolDataAdapter;
import chenjunfu2.earlycompat.util.MultiStageBlockProtocolStateAdapter;
import com.llamalad7.mixinextras.sugar.Local;
import fi.dy.masa.litematica.util.EasyPlaceProtocol;
import fi.dy.masa.litematica.util.WorldUtils;
import net.fabricmc.api.EnvType;import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.item.VerticallyAttachableBlockItem;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs.EASY_PLACE_V2_PROTOCOL_EXTRA;
import static chenjunfu2.earlycompat.util.EasyPlaceExtraProtocolHelper.*;

@Mixin(WorldUtils.class)
@Environment(EnvType.CLIENT)
public abstract class WorldUtilsMixin_LitematicaProtocolCompat
{
	// ============ applyCarpetProtocolHitVec hooks (works in sakura fork) ============

	@Inject
	(
		method = "applyCarpetProtocolHitVec(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
		cancellable = true,
		at = @At(value = "HEAD")
	)
	private static void replaceExtraProtocol(BlockPos pos, BlockState state, Vec3d hitVecIn, CallbackInfoReturnable<Vec3d> cir)
	{
		EarlyCompat.LOGGER.info("[Protocol] applyCarpetProtocolHitVec called for {} at {}", state.getBlock(), pos);
		if(!EarlyCompatS2ClientHandler.isServerSupportsExtraProtocol() || !EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue())
		{
			EarlyCompat.LOGGER.info("[Protocol] Skipped: serverSupport={} configExtra={}",
				EarlyCompatS2ClientHandler.isServerSupportsExtraProtocol(),
				EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue());
			return;
		}

		Block block = state.getBlock();

		int wallProtocolValue = 0;
		boolean isWallBlock = false;
		if(block.asItem() instanceof VerticallyAttachableBlockItem verticallyAttachableBlockItem)
		{
			isWallBlock = true;

			if(block.equals(((VerticallyAttachableBlockItemAccessor)verticallyAttachableBlockItem).esrlycompat$getWallBlock()))
			{
				DirectionProperty dir = BlockPlacer.getFirstDirectionProperty(state);
				if(dir != null)
				{
					int facingIndex = state.get(dir).ordinal() - 2;
					wallProtocolValue = ((facingIndex & 0b0000_0011) << 1);
				}
				wallProtocolValue |= 0b0000_0001;
			}
		}

		if(!(block instanceof BlockProtocolStateAdapter blockProtocolStateAdapter))
		{
			if(isWallBlock)
			{
				cir.setReturnValue(encodeProtocolValueToHitVecX(wallProtocolValue, hitVecIn));
				cir.cancel();
			}
			return;
		}

		if(blockProtocolStateAdapter.earlycompat$getProtocolType() != BlockProtocolStateAdapter.ProtocolType.REPLACE)
		{
			return;
		}

		int protocolRawValue = blockProtocolStateAdapter.earlycompat$toProtocolValue(0, state);
		Vec3d returnValue;
		if(isWallBlock)
		{
			if((wallProtocolValue & 0b0000_0001) == 0b0000_0001)
			{
				protocolRawValue = (protocolRawValue << 3) | (wallProtocolValue & 0b0000_0111);
			}
			else
			{
				protocolRawValue <<= 1;
			}
			returnValue = encodeProtocolValueToHitVecX(protocolRawValue, hitVecIn);
		}
		else
		{
			returnValue = encodeExtraProtocolValueToHitVecX(protocolRawValue, hitVecIn);
		}

		cir.setReturnValue(returnValue);
		cir.cancel();
	}

	@ModifyVariable
	(
		method = "applyCarpetProtocolHitVec(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
		at = @At(value = "TAIL"),
		name = "protocolValue"
	)
	private static int addExtraProtocol(int protocolValue, @Local(name = "state") BlockState state)
	{
		if(!EarlyCompatS2ClientHandler.isServerSupportsExtraProtocol() || !EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue())
		{
			return protocolValue;
		}

		if(!(state.getBlock() instanceof BlockProtocolStateAdapter blockProtocolStateAdapter))
		{
			return protocolValue;
		}

		if(blockProtocolStateAdapter.earlycompat$getProtocolType() != BlockProtocolStateAdapter.ProtocolType.ADDED)
		{
			return protocolValue;
		}

		int newProtocolValue = addExtraProtocolBit(blockProtocolStateAdapter.earlycompat$toProtocolValue(protocolValue, state));
		return newProtocolValue;
	}

	// ============ handleEasyPlace hooks (sakura fork main flow) ============

	@ModifyVariable
	(
		method = "handleEasyPlace(Lnet/minecraft/client/MinecraftClient;)Z",
		at = @At(value = "HEAD"),
		argsOnly = true
	)
	private static MinecraftClient onHandleEasyPlace(MinecraftClient mc)
	{
		// Signal that easy place is active — rail mixin reads this on server thread
		EarlyCompat.IS_EASY_PLACING = true;
		return mc;
	}

	@Inject
	(
		method = "handleEasyPlace(Lnet/minecraft/client/MinecraftClient;)Z",
		at = @At(value = "TAIL")
	)
	private static void afterHandleEasyPlace(MinecraftClient mc, CallbackInfoReturnable<Boolean> cir)
	{
		EarlyCompat.IS_EASY_PLACING = false;
		if(EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue())
		{
			WorldUtils.setEasyPlaceLastPickBlockTime();
		}
	}
}
