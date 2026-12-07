package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.block.AlbumJukeboxBlock;
import gg.moonflower.etched.common.block.EtchingTableBlock;
import gg.moonflower.etched.common.block.RadioBlock;
import gg.moonflower.etched.common.blockentity.AlbumJukeboxBlockEntity;
import gg.moonflower.etched.common.blockentity.RadioBlockEntity;
import gg.moonflower.etched.common.item.PortalRadioItem;
import gg.moonflower.etched.core.Etched;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;

public class EtchedBlocks {

    public static final RegistryEntry<Block> ETCHING_TABLE = registerWithItem("etching_table", EtchingTableBlock::new,
            () -> BlockBehaviour.Properties.of().mapColor(MapColor.PODZOL).strength(2.5F).sound(SoundType.WOOD));
    public static final RegistryEntry<Block> ALBUM_JUKEBOX = registerWithItem("album_jukebox", AlbumJukeboxBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.JUKEBOX));
    public static final RegistryEntry<Block> RADIO = registerWithItem("radio", RadioBlock::new,
            () -> BlockBehaviour.Properties.ofFullCopy(Blocks.JUKEBOX).noOcclusion());
    public static final RegistryEntry<Item> PORTAL_RADIO_ITEM = EtchedItems.register("portal_radio",
            (Function<Item.Properties, Item>) properties -> new PortalRadioItem(RADIO.get(), properties), Item.Properties::new);

    public static final RegistryEntry<BlockEntityType<AlbumJukeboxBlockEntity>> ALBUM_JUKEBOX_BE = RegistryEntry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "album_jukebox",
            () -> FabricBlockEntityTypeBuilder.create(AlbumJukeboxBlockEntity::new, ALBUM_JUKEBOX.get()).build());
    public static final RegistryEntry<BlockEntityType<RadioBlockEntity>> RADIO_BE = RegistryEntry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "radio",
            () -> FabricBlockEntityTypeBuilder.create(RadioBlockEntity::new, RADIO.get()).build());

    /**
     * Registers a block together with its {@link BlockItem}. 26.1 requires both the block properties
     * and the item properties to carry their registry id before the instance is constructed.
     */
    private static <R extends Block> RegistryEntry<R> registerWithItem(String id, Function<BlockBehaviour.Properties, R> blockFactory, Supplier<BlockBehaviour.Properties> blockProperties) {
        ResourceKey<Block> blockKey = ResourceKey.create(Registries.BLOCK, Etched.etchedPath(id));
        RegistryEntry<R> block = RegistryEntry.register(BuiltInRegistries.BLOCK, id, () -> blockFactory.apply(blockProperties.get().setId(blockKey)));
        // 26.1 derives the description id from the properties, and BlockItem no longer overrides
        // getDescriptionId(), so block items need the "block." prefix explicitly (block.etched.x).
        EtchedItems.register(id, properties -> new BlockItem(block.get(), properties), () -> new Item.Properties().useBlockDescriptionPrefix());
        return block;
    }

    public static void register() {
    }
}
