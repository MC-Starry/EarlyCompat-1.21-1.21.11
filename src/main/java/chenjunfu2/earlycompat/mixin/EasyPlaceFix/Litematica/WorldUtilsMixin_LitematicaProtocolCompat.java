package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Litematica;

import chenjunfu2.earlycompat.EarlyCompat;
import chenjunfu2.earlycompat.network.EarlyCompatS2ClientHandler;
import chenjunfu2.earlycompat.util.BlockProtocolStateAdapter;
import fi.dy.masa.litematica.util.WorldUtils;
import net.fabricmc.api.EnvType;import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs.EASY_PLACE_V2_PROTOCOL_EXTRA;
import static chenjunfu2.earlycompat.util.EasyPlaceExtraProtocolHelper.*;

@Mixin(WorldUtils.class)
@Environment(EnvType.CLIENT)
public abstract class WorldUtilsMixin_LitematicaProtocolCompat
{
	// Hook into applyPlacementProtocolV3 — sakura/mainline Litematica protocol entry
	@Inject(
		method = "applyPlacementProtocolV3(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
		cancellable = true,
		at = @At("HEAD")
	)
	private static void encodeEarlyCompatV3(BlockPos pos, BlockState state, Vec3d hitVecIn, CallbackInfoReturnable<Vec3d> cir)
	{
		encodeProtocol(pos, state, hitVecIn, cir);
	}

	// Hook into applyCarpetProtocolHitVec — fallback
	@Inject(
		method = "applyCarpetProtocolHitVec(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
		cancellable = true,
		at = @At("HEAD")
	)
	private static void encodeEarlyCompatCarpet(BlockPos pos, BlockState state, Vec3d hitVecIn, CallbackInfoReturnable<Vec3d> cir)
	{
		encodeProtocol(pos, state, hitVecIn, cir);
	}

	private static void encodeProtocol(BlockPos pos, BlockState state, Vec3d hitVecIn, CallbackInfoReturnable<Vec3d> cir)
	{
		if(!EarlyCompatS2ClientHandler.isServerSupportsExtraProtocol() || !EASY_PLACE_V2_PROTOCOL_EXTRA.getBooleanValue())
			return;

		Block block = state.getBlock();
		if(!(block instanceof BlockProtocolStateAdapter adapter)) return;
		if(adapter.earlycompat$getProtocolType() != BlockProtocolStateAdapter.ProtocolType.REPLACE) return;

		int protocolRawValue = adapter.earlycompat$toProtocolValue(0, state);
		Vec3d encodedHitVec = encodeExtraProtocolValueToHitVecX(protocolRawValue, hitVecIn);
		cir.setReturnValue(encodedHitVec);
		cir.cancel();
	}

	// Set IS_EASY_PLACING for rail mixin
	@Inject(method = "handleEasyPlace(Lnet/minecraft/client/MinecraftClient;)Z", at = @At("HEAD"))
	private static void onHandleEasyPlace(MinecraftClient mc, CallbackInfoReturnable<Boolean> cir)
	{
		EarlyCompat.IS_EASY_PLACING = true;
	}

	@Inject(method = "handleEasyPlace(Lnet/minecraft/client/MinecraftClient;)Z", at = @At("TAIL"))
	private static void afterHandleEasyPlace(MinecraftClient mc, CallbackInfoReturnable<Boolean> cir)
	{
		EarlyCompat.IS_EASY_PLACING = false;
	}
}
