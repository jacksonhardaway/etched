package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.common.component.AlbumCoverComponent;
import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.component.MusicTrackComponent;
import gg.moonflower.etched.common.component.OwnerComponent;
import gg.moonflower.etched.common.component.PausedComponent;
import gg.moonflower.etched.common.component.PlayingRecordComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;

import java.util.function.UnaryOperator;

public class EtchedComponents {

    public static final RegistryEntry<DataComponentType<TrackData>> ALBUM = register("album", builder -> builder
            .persistent(TrackData.CODEC)
            .networkSynchronized(TrackData.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<AlbumCoverComponent>> ALBUM_COVER = register("album_cover", builder -> builder
            .persistent(AlbumCoverComponent.CODEC)
            .networkSynchronized(AlbumCoverComponent.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<DiscAppearanceComponent>> DISC_APPEARANCE = register("disc_appearance", builder -> builder
            .persistent(DiscAppearanceComponent.CODEC)
            .networkSynchronized(DiscAppearanceComponent.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<MusicTrackComponent>> MUSIC = register("music", builder -> builder
            .persistent(MusicTrackComponent.CODEC)
            .networkSynchronized(MusicTrackComponent.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<MusicLabelComponent>> MUSIC_LABEL = register("music_label", builder -> builder
            .persistent(MusicLabelComponent.CODEC)
            .networkSynchronized(MusicLabelComponent.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<PausedComponent>> PAUSED = register("paused", builder -> builder
            .persistent(PausedComponent.CODEC)
            .networkSynchronized(PausedComponent.STREAM_CODEC)
            .cacheEncoding());
    public static final RegistryEntry<DataComponentType<PlayingRecordComponent>> PLAYING_RECORD = register("playing_record", builder -> builder
            .persistent(PlayingRecordComponent.CODEC)
            .networkSynchronized(PlayingRecordComponent.STREAM_CODEC)
            .cacheEncoding());

    public static final RegistryEntry<DataComponentType<OwnerComponent>> OWNER = register("owner", builder -> builder
            .persistent(OwnerComponent.CODEC)
            .networkSynchronized(OwnerComponent.STREAM_CODEC)
            .cacheEncoding());

    private static <T> RegistryEntry<DataComponentType<T>> register(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return RegistryEntry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, name, () -> builder.apply(DataComponentType.builder()).build());
    }

    public static void register() {
    }
}