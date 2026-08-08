package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Litematica;

import chenjunfu2.earlycompat.EarlyCompat;
import chenjunfu2.earlycompat.network.EarlyCompatS2ClientHandler;
import chenjunfu2.earlycompat.util.BlockProtocolStateAdapter;
import fi.dy.masa.litematica.util.PlacementHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs.EASY_PLACE_V2_PROTOCOL_EXTRA;
import static chenjunfu2.earlycompat.util.EasyPlaceExtraProtocolHelper.*;

@Mixin(PlacementHandler.class)
@Environment(EnvType.CLIENT)
public abstract class PlacementHandlerMixin_LitematicaProtocolCompat
{
	// Hook at HEAD of V2 to decode EarlyCompat protocol
	@Inject(
		method = "applyPlacementProtocolV2(Lnet/minecraft/block/BlockState;Lfi/dy/masa/litematica/util/PlacementHandler$UseContext;)Lnet/minecraft/block/BlockState;",
		cancellable = true,
		at = @At("HEAD")
	)
	private static void earlyCompatDecode(BlockState state, PlacementHandler.UseContext context, CallbackInfoReturnable<BlockState> cir)
	{
		if(!EarlyCompatS2ClientHandler.isServerSupportsExtraProtocol() || !EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue())
			return;

		Block block = state.getBlock();
		double relativeHitX = getRelativeHitX(context.getHitVec(), context.getPos());
		if(!isProtocol(relativeHitX)) return;

		int protocolValue = decodeProtocolValueFromHitDim(relativeHitX);
		if(!isExtraProtocol(protocolValue)) return;

		if(!(block instanceof BlockProtocolStateAdapter adapter)) return;
		if(adapter.earlycompat$getProtocolType() != BlockProtocolStateAdapter.ProtocolType.REPLACE) return;

		int rawProtocolValue = extraProtocolValueToRawProtocolValue(protocolValue);
		BlockState newState = adapter.earlycompat$fromProtocolValue(rawProtocolValue, state, context.getItemPlacementContext());
		if(newState != null) {
			EarlyCompat.LOGGER.info("[PlacementV2] Decoded protocol for {}", block);
			cir.setReturnValue(newState);
			cir.cancel();
		}
	}

	// Hook at HEAD of V3 for sakura-style protocol
	@Inject(
		method = "applyPlacementProtocolV3(Lnet/minecraft/block/BlockState;Lfi/dy/masa/litematica/util/PlacementHandler$UseContext;)Lnet/minecraft/block/BlockState;",
		cancellable = true,
		at = @At("HEAD")
	)
	private static void earlyCompatDecodeV3(BlockState state, PlacementHandler.UseContext context, CallbackInfoReturnable<BlockState> cir)
	{
		earlyCompatDecode(state, context, cir);
	}
}
