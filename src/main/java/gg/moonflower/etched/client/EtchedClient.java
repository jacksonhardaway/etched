package gg.moonflower.etched.client;

import gg.moonflower.etched.client.AlbumCoverCache;
import gg.moonflower.etched.client.BoomboxTracker;
import gg.moonflower.etched.client.render.EtchedModelLayers;
import gg.moonflower.etched.client.render.JukeboxMinecartRenderer;
import gg.moonflower.etched.client.render.item.AlbumCoverItemRenderer;
import gg.moonflower.etched.client.screen.AlbumCoverScreen;
import gg.moonflower.etched.client.screen.AlbumJukeboxScreen;
import gg.moonflower.etched.client.screen.BoomboxScreen;
import gg.moonflower.etched.client.screen.EditMusicDiscScreen;
import gg.moonflower.etched.client.screen.EtchingScreen;
import gg.moonflower.etched.client.screen.RadioScreen;
import gg.moonflower.etched.client.sound.SoundCache;
import gg.moonflower.etched.client.color.EtchedItemTint;
import gg.moonflower.etched.common.network.EtchedMessages;
import gg.moonflower.etched.core.mixin.client.ItemTintSourcesAccessor;
import gg.moonflower.etched.core.registry.EtchedEntities;
import gg.moonflower.etched.core.registry.EtchedMenus;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.EtchedClientEvents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.model.object.cart.MinecartModel;
import net.minecraft.server.packs.PackType;

public class EtchedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AlbumCoverCache.init();
        BoomboxTracker.init();
        SoundCache.init();

        MenuScreens.register(EtchedMenus.ETCHING_MENU.get(), EtchingScreen::new);
        MenuScreens.register(EtchedMenus.ALBUM_JUKEBOX_MENU.get(), AlbumJukeboxScreen::new);
        MenuScreens.register(EtchedMenus.BOOMBOX_MENU.get(), BoomboxScreen::new);
        MenuScreens.register(EtchedMenus.ALBUM_COVER_MENU.get(), AlbumCoverScreen::new);
        MenuScreens.register(EtchedMenus.RADIO_MENU.get(), RadioScreen::new);
        MenuScreens.register(EtchedMenus.EDIT_MUSIC_DISC_MENU.get(), EditMusicDiscScreen::new);

        EntityRendererRegistry.register(EtchedEntities.JUKEBOX_MINECART.get(), JukeboxMinecartRenderer::new);
        ModelLayerRegistry.registerModelLayer(EtchedModelLayers.JUKEBOX_MINECART, MinecartModel::createBodyLayer);

        ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(AlbumCoverItemRenderer.INSTANCE);

        ItemTintSourcesAccessor.etched$idMapper().put(Etched.etchedPath("tint"), EtchedItemTint.CODEC);

        EtchedClientEvents.register();
        EtchedMessages.registerClientReceivers();
    }
}
