package chenjunfu2.earlycompat.config;

import chenjunfu2.earlycompat.EarlyCompat;
import com.google.common.collect.ImmutableList;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fi.dy.masa.malilib.config.ConfigUtils;
import fi.dy.masa.malilib.config.IConfigBase;
import fi.dy.masa.malilib.config.options.ConfigBoolean;
import fi.dy.masa.malilib.util.FileUtils;
import fi.dy.masa.malilib.util.JsonUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.nio.file.Files;
import java.nio.file.Path;

@Environment(EnvType.CLIENT)
public class LitematicaEarlyCompatConfigs
{
	public static final String CONFIG_FILE_NAME = EarlyCompat.MOD_ID + ".json";

	public static final ConfigBoolean EASY_PLACE_V2_PROTOCOL_EXTRA = new ConfigBoolean("easyPlaceV2ProtocolExtra", true, "easyPlaceV2ProtocolExtra_Comment");
	public static final ConfigBoolean EASY_PLACE_RAIL_BLOCK_NO_SHAPE_UPDATE = new ConfigBoolean("easyPlaceRailBlockNoShapeUpdate", true, "easyPlaceRailBlockNoShapeUpdate_Comment");
	public static final ConfigBoolean EASY_PLACE_CRAFTER_LOCK_SLOT = new ConfigBoolean("easyPlaceCrafterLockSlot", true, "easyPlaceCrafterLockSlot_Comment");

	public static final ImmutableList<IConfigBase> OPTIONS = ImmutableList.of
	(
		EASY_PLACE_V2_PROTOCOL_EXTRA,
		EASY_PLACE_RAIL_BLOCK_NO_SHAPE_UPDATE,
		EASY_PLACE_CRAFTER_LOCK_SLOT
	);

	// malilib 0.27+ FileUtils.getConfigDirectory() returns java.nio.file.Path instead of java.io.File,
	// so config file handling uses the Path API (parseJsonFileAsPath / writeJsonToFileAsPath) here.

	public static void loadFromFile()
    {
        Path configFile = FileUtils.getConfigDirectory().resolve(CONFIG_FILE_NAME);

        if (Files.isRegularFile(configFile) && Files.isReadable(configFile))
        {
            JsonElement element = JsonUtils.parseJsonFileAsPath(configFile);

            if (element != null && element.isJsonObject())
            {
                JsonObject root = element.getAsJsonObject();
                ConfigUtils.readConfigBase(root, "options", OPTIONS);
            }
        }
    }

    public static void saveToFile()
    {
        Path dir = FileUtils.getConfigDirectory();

        if (Files.isDirectory(dir) || FileUtils.createDirectoriesIfMissing(dir))
        {
            JsonObject root = new JsonObject();
            ConfigUtils.writeConfigBase(root, "options", OPTIONS);
            JsonUtils.writeJsonToFileAsPath(root, dir.resolve(CONFIG_FILE_NAME));
        }
    }
}
