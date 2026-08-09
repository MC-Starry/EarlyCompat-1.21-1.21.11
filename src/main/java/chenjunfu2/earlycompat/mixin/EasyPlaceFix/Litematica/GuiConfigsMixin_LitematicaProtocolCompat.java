package chenjunfu2.earlycompat.mixin.EasyPlaceFix.Litematica;

import chenjunfu2.earlycompat.accessor.ConfigGuiTabAccessor;
import chenjunfu2.earlycompat.config.LitematicaEarlyCompatConfigs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.gui.GuiConfigs;
import fi.dy.masa.malilib.gui.GuiConfigsBase;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(GuiConfigs.class)
@Environment(EnvType.CLIENT)
public abstract class GuiConfigsMixin_LitematicaProtocolCompat extends GuiConfigsBase
{
	public GuiConfigsMixin_LitematicaProtocolCompat(int listX, int listY, String modId, Screen parent, String titleKey, Object... args)
	{
		super(listX, listY, modId, parent, titleKey, args);
	}

	/*
	 * litematica 0.26+ builds the config tab buttons in a loop over ConfigGuiTab.values().
	 * The EARLY_COMPAT enum value injected by ConfigGuiTabMixin is picked up by that loop
	 * automatically, so no initGui @WrapOperation is needed on this branch anymore.
	 * (On older litematica the tab button was appended after the 6th createButton call.)
	 */

	@Inject
	(
		method = "Lfi/dy/masa/litematica/gui/GuiConfigs;getConfigs()Ljava/util/List;",
		at = @At("HEAD"),
		cancellable = true,
		remap = false
	)
	private void getConfigs(CallbackInfoReturnable<List<ConfigOptionWrapper>> cir)
	{
		if (ConfigGuiTabAccessor.EARLY_COMPAT_TAB_KEY == DataManager.getConfigGuiTab())
		{
			cir.setReturnValue(ConfigOptionWrapper.createFor(LitematicaEarlyCompatConfigs.OPTIONS));
			cir.cancel();
		}
	}
}
