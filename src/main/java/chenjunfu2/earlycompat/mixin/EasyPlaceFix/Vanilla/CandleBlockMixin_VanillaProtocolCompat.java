package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Vanilla;

import chenjunfu2.earlycompat.util.BlockProtocolStateAdapter;
import chenjunfu2.earlycompat.util.MultiStageBlockProtocolStateAdapter;
import net.minecraft.block.BlockState;
import net.minecraft.block.CandleBlock;
import net.minecraft.item.ItemPlacementContext;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CandleBlock.class)
public abstract class CandleBlockMixin_VanillaProtocolCompat implements MultiStageBlockProtocolStateAdapter, BlockProtocolStateAdapter
{
	@Override
	public void earlycompat$setLoopCount(LoopContext ctx)
	{
		boolean isCandle = ctx.stateClient.isOf((CandleBlock)(Object)this);
		int curCandles = isCandle ? ctx.stateClient.get(CandleBlock.CANDLES) : 0;
		int targetCandles = ctx.stateSchematic.get(CandleBlock.CANDLES);
		
		if(targetCandles > curCandles)
		{
			ctx.loopCount = targetCandles - curCandles;
		}
		else
		{
			ctx.loopCount = 0;
		}
	}
	
	@Override
	public int earlycompat$toProtocolValueLoop(LoopContext ctx)
	{
		return (ctx.stateSchematic.get(CandleBlock.CANDLES) - 1) & 0b0011;//2bit 1~4 -> 0~3
	}
	
	@Override
	public @Nullable BlockState earlycompat$fromProtocolValue(int extraProtocolValue, BlockState fromState, ItemPlacementContext context)
	{
		int maxCandles = (extraProtocolValue & 0b0011) + 1;
		if(fromState.get(CandleBlock.CANDLES) > maxCandles)//获取一下当前自动生成的下一级
		{
			return null;
		}

		return fromState;
	}
	
	
	//下面无用
	@Override
	public int earlycompat$toProtocolValue(int protocolValue, BlockState fromState)
	{
		return 0;
	}

	@Override
	public @NotNull ProtocolType earlycompat$getProtocolType()
	{
		return ProtocolType.REPLACE;
	}
}
