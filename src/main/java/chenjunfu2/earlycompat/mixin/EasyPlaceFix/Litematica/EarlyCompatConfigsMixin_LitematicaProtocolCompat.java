package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Litematica;

import chenjunfu2.earlycompat.EarlyCompat;
import chenjunfu2.earlycompat.config.EarlyCompatConfigs;
import chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(EarlyCompatConfigs.class)
@Environment(EnvType.CLIENT)
public class EarlyCompatConfigsMixin_LitematicaProtocolCompat
{
	@Overwrite(remap = false)
	public static boolean EASY_PLACE_RAIL_BLOCK_NO_SHAPE_UPDATE()
	{
		boolean val = LitematicaEarlyCompatConfigs.EASY_PLACE_RAIL_BLOCK_NO_SHAPE_UPDATE.getBooleanValue();
		EarlyCompat.EASY_PLACE_RAIL_NO_UPDATE = val; // sync to common class for server mixin
		return val;
	}
	
	@Overwrite(remap = false)
	public static boolean EASY_PLACE_CRAFTER_LOCK_SLOT()
	{
		return LitematicaEarlyCompatConfigs.EASY_PLACE_CRAFTER_LOCK_SLOT.getBooleanValue();
	}
}
