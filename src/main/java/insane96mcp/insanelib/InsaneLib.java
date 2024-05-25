package insane96mcp.insanelib;

import insane96mcp.insanelib.data.JsonFeatureDataReloadListener;
import insane96mcp.insanelib.network.NetworkHandler;
import insane96mcp.insanelib.setup.ClientSetup;
import insane96mcp.insanelib.setup.Config;
import insane96mcp.insanelib.setup.ILRegistries;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

@Mod(InsaneLib.MOD_ID)
public class InsaneLib
{
    public static final Logger LOGGER = LogManager.getLogger();
    public static final String MOD_ID = "insanelib";
    public static final String RESOURCE_PREFIX = MOD_ID + ":";

    public static DecimalFormat ONE_DECIMAL_FORMATTER;

    public InsaneLib(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, Config.COMMON_SPEC);
        modBus.addListener(ClientSetup::init);
        modBus.addListener(InsaneLib::clientSetup);
        modBus.addListener(this::preInit);
        NeoForge.EVENT_BUS.register(this);
        ILRegistries.ENTITIES.register(modBus);
        ILRegistries.GLOBAL_LOOT_MODIFIERS.register(modBus);
    }

    public void preInit(FMLCommonSetupEvent event) {
        NetworkHandler.init();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public void onAddReloadListener(AddReloadListenerEvent event) {
        JsonFeatureDataReloadListener.reloadContext = event.getConditionContext();
        event.addListener(JsonFeatureDataReloadListener.INSTANCE);
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        DecimalFormatSymbols DECIMAL_FORMAT_SYMBOLS = new DecimalFormatSymbols(Minecraft.getInstance().getLocale());
        ONE_DECIMAL_FORMATTER = new DecimalFormat("#.#", DECIMAL_FORMAT_SYMBOLS);
    }
}
