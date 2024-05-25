package insane96mcp.insanelib.setup;

import insane96mcp.insanelib.InsaneLib;
import insane96mcp.insanelib.base.Module;
import insane96mcp.insanelib.module.Modules;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

@EventBusSubscriber(modid = InsaneLib.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public class Config {
	public static final ModConfigSpec COMMON_SPEC;
	public static final CommonConfig COMMON;

	public static final ModConfigSpec.Builder builder;

	static {
		builder = new ModConfigSpec.Builder();
		final Pair<CommonConfig, ModConfigSpec> specPair = builder.configure(CommonConfig::new);
		COMMON = specPair.getLeft();
		COMMON_SPEC = specPair.getRight();
	}

	public static class CommonConfig {
		public CommonConfig(final ModConfigSpec.Builder builder) {
			Modules.init();
			Module.loadFeatures(ModConfig.Type.COMMON, InsaneLib.MOD_ID, this.getClass().getClassLoader());
		}
	}
}