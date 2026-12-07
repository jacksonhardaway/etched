package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.item.AlbumCoverItem;
import gg.moonflower.etched.common.item.BoomboxItem;
import gg.moonflower.etched.common.item.MinecartJukeboxItem;
import gg.moonflower.etched.common.item.EtchedMusicDiscItem;
import gg.moonflower.etched.common.item.MusicLabelItem;
import gg.moonflower.etched.core.Etched;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;
import java.util.function.Supplier;

public class EtchedItems {

    public static final RegistryEntry<MusicLabelItem> MUSIC_LABEL = register("music_label", MusicLabelItem::new, () -> new Item.Properties().component(EtchedComponents.MUSIC_LABEL.get(), MusicLabelComponent.DEFAULT));
    public static final RegistryEntry<Item> BLANK_MUSIC_DISC = register("blank_music_disc", Item::new, Item.Properties::new);
    public static final RegistryEntry<Item> ETCHED_MUSIC_DISC = register("etched_music_disc", EtchedMusicDiscItem::new, () -> new Item.Properties().component(EtchedComponents.DISC_APPEARANCE.get(), DiscAppearanceComponent.DEFAULT).stacksTo(1));
    public static final RegistryEntry<MinecartJukeboxItem> JUKEBOX_MINECART = register("jukebox_minecart", MinecartJukeboxItem::new, () -> new Item.Properties().stacksTo(1));
    public static final RegistryEntry<BoomboxItem> BOOMBOX = register("boombox", BoomboxItem::new, () -> new Item.Properties().stacksTo(1));
    public static final RegistryEntry<AlbumCoverItem> ALBUM_COVER = register("album_cover", AlbumCoverItem::new, () -> new Item.Properties().stacksTo(1));

    /**
     * Registers an item, making sure its {@link Item.Properties} carries the registry id that 26.1
     * requires ({@code Item.Properties#itemIdOrThrow} throws otherwise).
     */
    static <T extends Item> RegistryEntry<T> register(String name, Function<Item.Properties, T> factory, Supplier<Item.Properties> properties) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Etched.etchedPath(name));
        return RegistryEntry.register(BuiltInRegistries.ITEM, name, () -> factory.apply(properties.get().setId(key)));
    }

    public static void register() {
    }
}
