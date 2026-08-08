package chenjunfu2.earlycompat.mixin;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.SemanticVersion;
import net.fabricmc.loader.api.VersionParsingException;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.MixinEnvironment;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import chenjunfu2.earlycompat.EarlyCompat;

import java.util.List;
import java.util.Set;

public class MixinPlugin implements IMixinConfigPlugin
{
	// 1.21+ has Crafter, Copper Bulb, Decorated Pot as vanilla blocks — always available
	private static final boolean IS_DECORATED_POT_AVAILABLE = true;
	private static final boolean IS_CRAFTER_AVAILABLE = true;
	private static final boolean IS_COPPER_BULB_AVAILABLE = true;

	private boolean isFabricCarpetAvailable = false;
	private boolean isCarpetExtraAvailable = false;
	private boolean isPluslsCarpetAdditionAvailable = false;
	
	private boolean isMagicLibAvailable = false;
	private boolean isMalilibAvailable = false;
	
	private boolean isMasaGadgetAvailable = false;
	private boolean isLitematicaAvailable = false;
	
	private boolean checkVersionConstraint(SemanticVersion installed, String constraint) throws VersionParsingException
	{
		if(constraint.equals("*"))
		{
			return true;//匹配任意版本
		}
		else if (constraint.endsWith("+"))
		{
			String minVerStr = constraint.substring(0, constraint.length() - 1);
			SemanticVersion minVer = SemanticVersion.parse(minVerStr);
			return installed.compareTo(minVer) >= 0;
		}
		else if (constraint.endsWith("-"))
		{
			String maxVerStr = constraint.substring(0, constraint.length() - 1);
			SemanticVersion maxVer = SemanticVersion.parse(maxVerStr);
			return installed.compareTo(maxVer) <= 0;
		}
		else if (constraint.contains(".."))
		{
			String[] parts = constraint.split("\\.\\.");
			if (parts.length != 2)
			{
				EarlyCompat.LOGGER.warn("Invalid range constraint: {}", constraint);
				return false;
			}
			SemanticVersion lower = SemanticVersion.parse(parts[0]);
			SemanticVersion upper = SemanticVersion.parse(parts[1]);
			return installed.compareTo(lower) >= 0 && installed.compareTo(upper) <= 0;
		}
		else
		{
			SemanticVersion required = SemanticVersion.parse(constraint);
			return installed.compareTo(required) == 0;
		}
	}
	
	private boolean checkModVersion(String modName, String modId, String versionConstraint)
	{
		String trimVersionConstraint = versionConstraint.trim();//去除空白
		return FabricLoader.getInstance().getModContainer(modId)
			.map(container ->
			{
				try
				{
					SemanticVersion installed = SemanticVersion.parse
					(
						container.getMetadata().getVersion().getFriendlyString()
					);
					
					boolean satisfied = checkVersionConstraint(installed, trimVersionConstraint);
					if (satisfied)
					{
						EarlyCompat.LOGGER.info("{} version {} satisfies constraint {}, loaded",
							modName, installed.getFriendlyString(), trimVersionConstraint);
					}
					else
					{
						EarlyCompat.LOGGER.warn("{} version {} does NOT satisfy constraint {}, skipping",
							modName, installed.getFriendlyString(), trimVersionConstraint);
					}
					
					return satisfied;
				}
				catch (VersionParsingException e)
				{
					EarlyCompat.LOGGER.warn("Failed to parse version of {}: {}, skipping", modName, e.getMessage());
					return false;
				}
			})
			.orElseGet(() ->
			{
				EarlyCompat.LOGGER.info("{} not found, skipping", modName);
				return false;
			});
	}
	
	@Override
	public void onLoad(String mixinPackage)
	{
		MixinEnvironment.Side side = MixinEnvironment.getCurrentEnvironment().getSide();
		if(side == MixinEnvironment.Side.CLIENT)
		{
			EarlyCompat.LOGGER.info("onLoad environment: CLIENT");
		}
		else if(side == MixinEnvironment.Side.SERVER)
		{
			EarlyCompat.LOGGER.info("onLoad environment: SERVER");
		}
		else
		{
			EarlyCompat.LOGGER.info("onLoad environment: UNKNOWN");
		}
		
		// 1.21+ has Crafter, Copper Bulb, Decorated Pot as vanilla blocks — always available
		EarlyCompat.LOGGER.info("Crafter/CopperBulb/DecoratedPot are vanilla in 1.21+ — always loaded");

		//Carpet家族（协议提供者）
		isFabricCarpetAvailable = checkModVersion("Carpet","carpet","1.4.147+");
		isCarpetExtraAvailable = checkModVersion("CarpetExtra","carpet-extra","1.4.147+") && isFabricCarpetAvailable;
		isPluslsCarpetAdditionAvailable = checkModVersion("PluslsCarpetAddition","pca-1_21","1.0.0+") && isFabricCarpetAvailable;

		//前置库（库提供者）
		isMagicLibAvailable = checkModVersion("MagicLib","magiclib","0.8.600+");
		isMalilibAvailable = checkModVersion("MaLiLib", "malilib", "0.20.0+");

		//MASA家族（协议使用者）
		isMasaGadgetAvailable = checkModVersion("MasaGadget","masa_gadget_mod","4.1.0+") && isMagicLibAvailable && isMalilibAvailable;
		isLitematicaAvailable = checkModVersion("Litematica","litematica","0.16.0+") && isMalilibAvailable;
	}
	
	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName)
	{
		// 原版BUG修复
		if(mixinClassName.endsWith("_VanillaBugFix"))
		{
			return true;
		}
		
		// PCA原版修复
		if(mixinClassName.endsWith("_PcaVanillaCompat"))
		{
			return isPluslsCarpetAdditionAvailable;
		}
		
		// PCA陶罐 — vanilla in 1.21+
		if (mixinClassName.endsWith("_PcaDecoratedPotEarlyCompat"))
		{
			return isPluslsCarpetAdditionAvailable; // DecoratedPot is vanilla, no extra mod needed
		}

		// PCA合成器 — vanilla in 1.21+
		if (mixinClassName.endsWith("_PcaCrafterEarlyCompat"))
		{
			return isPluslsCarpetAdditionAvailable; // Crafter is vanilla, no extra mod needed
		}

		// Masa原版方块同步修复
		if(mixinClassName.endsWith("_MasaVanillaCompat"))
		{
			return isMasaGadgetAvailable;
		}

		// Masa陶罐 — vanilla in 1.21+
		if(mixinClassName.endsWith("_MasaDecoratedPotEarlyCompat"))
		{
			return isMasaGadgetAvailable; // DecoratedPot is vanilla
		}

		// Masa合成器 — vanilla in 1.21+
		if(mixinClassName.endsWith("_MasaCrafterEarlyCompat"))
		{
			return isMasaGadgetAvailable; // Crafter is vanilla
		}

		// Malilib原版修复
		if(mixinClassName.endsWith("_MalilibVanillaCompat"))
		{
			return isMalilibAvailable;
		}

		// Malilib合成器 — vanilla in 1.21+
		if(mixinClassName.endsWith("_MalilibCrafterEarlyCompat"))
		{
			return isMalilibAvailable; // Crafter is vanilla
		}

		// 原版协议实现
		if(mixinClassName.endsWith("_VanillaProtocolCompat"))
		{
			return isLitematicaAvailable || isCarpetExtraAvailable;
		}

		// 铜灯协议 — vanilla in 1.21+
		if(mixinClassName.endsWith("_CopperBlubEarlyProtocolCompat"))
		{
			return true; // Copper Bulb is vanilla in 1.21+
		}

		// 合成器协议 — vanilla in 1.21+
		if(mixinClassName.endsWith("_CrafterEarlyProtocolCompat"))
		{
			return true; // Crafter is vanilla in 1.21+
		}
		
		// Carpet Extra轻松放置协议修复
		if(mixinClassName.endsWith("_CarpetExtraProtocolCompat"))
		{
			return isCarpetExtraAvailable;
		}
		
		// Litematica轻松放置协议修复
		if(mixinClassName.endsWith("_LitematicaProtocolCompat"))
		{
			return isLitematicaAvailable;
		}
		
		// 剩下全部不允许通过（正常绝对不应该出现）
		EarlyCompat.LOGGER.warn("Skipping mixin {} for target {} (conditions not met)", mixinClassName, targetClassName);
		return false;
	}
	
	@Override public String getRefMapperConfig() { return null; }
	
	@Override public void acceptTargets(
		Set<String> myTargets, Set<String> otherTargets) {}
	
	@Override public List<String> getMixins() { return null; }
	
	@Override public void preApply(
		String targetClassName, ClassNode targetClass,
		String mixinClassName, IMixinInfo mixinInfo) {}
	
	@Override public void postApply(
		String targetClassName, ClassNode targetClass,
		String mixinClassName, IMixinInfo mixinInfo) {}
}