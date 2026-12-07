package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.menu.AlbumCoverMenu;
import gg.moonflower.etched.common.menu.AlbumJukeboxMenu;
import gg.moonflower.etched.common.menu.BoomboxMenu;
import gg.moonflower.etched.common.menu.EditMusicDiscMenu;
import gg.moonflower.etched.common.menu.EtchingMenu;
import gg.moonflower.etched.common.menu.RadioMenu;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class EtchedMenus {

    public static final RegistryEntry<MenuType<EtchingMenu>> ETCHING_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "etching_table", () -> new MenuType<>(EtchingMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<AlbumJukeboxMenu>> ALBUM_JUKEBOX_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "album_jukebox", () -> new ExtendedMenuType<AlbumJukeboxMenu, BlockPos>((windowId, inv, pos) -> new AlbumJukeboxMenu(windowId, inv, pos), BlockPos.STREAM_CODEC));
    public static final RegistryEntry<MenuType<BoomboxMenu>> BOOMBOX_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "boombox", () -> new MenuType<>(BoomboxMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<AlbumCoverMenu>> ALBUM_COVER_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "album_cover", () -> new MenuType<>(AlbumCoverMenu::new, FeatureFlags.VANILLA_SET));
    public static final RegistryEntry<MenuType<RadioMenu>> RADIO_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "radio", () -> new ExtendedMenuType<RadioMenu, String>((windowId, inv, url) -> new RadioMenu(windowId, url), ByteBufCodecs.STRING_UTF8));

    public static final RegistryEntry<MenuType<EditMusicDiscMenu>> EDIT_MUSIC_DISC_MENU = RegistryEntry.register(BuiltInRegistries.MENU, "edit_music_disc",
            () -> new ExtendedMenuType<EditMusicDiscMenu, Integer>((windowId, inv, slot) -> new EditMusicDiscMenu(windowId, inv, slot), ByteBufCodecs.VAR_INT));

    public static void register() {
    }
}
