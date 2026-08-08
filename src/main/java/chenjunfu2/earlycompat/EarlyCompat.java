package chenjunfu2.earlycompat;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EarlyCompat implements ModInitializer
{
	public static final String MOD_ID = "earlycompat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static boolean IS_SERVER_ENV = false;
	public static String VERSION = "NaN";

	@Override
	public void onInitialize()
	{
		var loaderInstance = FabricLoader.getInstance();

		// setting info
		IS_SERVER_ENV = loaderInstance.getEnvironmentType() == EnvType.SERVER;
		VERSION = loaderInstance.getModContainer(MOD_ID).orElseThrow(RuntimeException::new).getMetadata().getVersion().getFriendlyString();

		// Network registration requires 1.21-compatible fanetlib + mod jars
		// Uncomment when dependencies are available:
		// EarlyCompatNetwork.registerPackets();
		// EarlyCompatNetwork.registerServerEvents();
		// if(!IS_SERVER_ENV) { EarlyCompatNetwork.registerClientEvents(); }
	}
}
