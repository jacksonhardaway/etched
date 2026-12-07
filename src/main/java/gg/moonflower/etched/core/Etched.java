package gg.moonflower.etched.core;

import gg.moonflower.etched.api.sound.download.SoundSourceManager;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.network.EtchedMessages;
import gg.moonflower.etched.common.sound.download.BandcampSource;
import gg.moonflower.etched.common.sound.download.SoundCloudSource;
import gg.moonflower.etched.core.registry.EtchedBlocks;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedCreativeTab;
import gg.moonflower.etched.core.registry.EtchedEntities;
import gg.moonflower.etched.core.registry.EtchedItems;
import gg.moonflower.etched.core.registry.EtchedMenus;
import gg.moonflower.etched.core.registry.EtchedRecipes;
import gg.moonflower.etched.core.registry.EtchedSounds;
import gg.moonflower.etched.core.registry.EtchedTags;
import gg.moonflower.etched.core.registry.EtchedVillagers;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class Etched implements ModInitializer {

    public static final String MOD_ID = "etched";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final EtchedConfig.Client CLIENT_CONFIG = new EtchedConfig.Client();
    public static final EtchedConfig.Server SERVER_CONFIG = new EtchedConfig.Server();

    public static boolean isSophisticatedCoreLoaded() {
        return FabricLoader.getInstance().isModLoaded("sophisticatedcore");
    }

    @Override
    public void onInitialize() {
        CLIENT_CONFIG.load(FabricLoader.getInstance().getConfigDir().resolve("etched-client.json"));
        SERVER_CONFIG.load(FabricLoader.getInstance().getConfigDir().resolve("etched-server.json"));

        EtchedComponents.register();
        EtchedSounds.register();
        EtchedRecipes.register();
        EtchedItems.register();
        EtchedBlocks.register();
        EtchedCreativeTab.register();
        EtchedEntities.register();
        EtchedMenus.register();
        EtchedTags.register();
        EtchedVillagers.register();

        SoundSourceManager.registerSource(new SoundCloudSource());
        SoundSourceManager.registerSource(new BandcampSource());

        EtchedMessages.init();

        LOGGER.info("Etched initialized");
    }

    public static Identifier etchedPath(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    // TODO(fabric): washing dyed music labels in a cauldron needs an access-widened
    // CauldronInteraction.Dispatcher#put; the API is package private in 26.1.2.
}