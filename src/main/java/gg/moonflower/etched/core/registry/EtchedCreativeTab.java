package gg.moonflower.etched.core.registry;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * Dedicated creative tab for everything the mod adds (26.1: tabs are ordinary registry entries, and
 * Fabric API appends them to the creative menu via {@code FabricCreativeModeTab.builder()}).
 */
public class EtchedCreativeTab {

    public static final RegistryEntry<CreativeModeTab> TAB = RegistryEntry.register(BuiltInRegistries.CREATIVE_MODE_TAB, "main",
            () -> FabricCreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.etched.main"))
                    .icon(() -> new ItemStack(EtchedItems.BOOMBOX.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(EtchedItems.MUSIC_LABEL.get());
                        output.accept(EtchedItems.BLANK_MUSIC_DISC.get());
                        output.accept(EtchedItems.ETCHED_MUSIC_DISC.get());
                        output.accept(EtchedItems.BOOMBOX.get());
                        output.accept(EtchedItems.ALBUM_COVER.get());
                        output.accept(EtchedItems.JUKEBOX_MINECART.get());
                        output.accept(EtchedBlocks.ETCHING_TABLE.get());
                        output.accept(EtchedBlocks.ALBUM_JUKEBOX.get());
                        output.accept(EtchedBlocks.RADIO.get());
                        output.accept(EtchedBlocks.PORTAL_RADIO_ITEM.get());
                    })
                    .build());

    public static void register() {
    }
}
