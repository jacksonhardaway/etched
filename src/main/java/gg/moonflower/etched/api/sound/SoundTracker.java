package gg.moonflower.etched.api.sound;

import gg.moonflower.etched.api.record.PlayableRecord;
import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.api.sound.source.AudioSource;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import gg.moonflower.etched.common.block.AlbumJukeboxBlock;
import gg.moonflower.etched.common.block.RadioBlock;
import gg.moonflower.etched.common.blockentity.AlbumJukeboxBlockEntity;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.registry.EtchedTags;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.ChannelAccess;
import gg.moonflower.etched.core.mixin.client.SoundEngineAccessor;
import gg.moonflower.etched.core.mixin.client.SoundManagerAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.CommonLevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.DoubleSupplier;

/**
 * Tracks entity sounds and all etched playing sounds for the client side.
 *
 * @author Ocelot
 * @since 2.0.0
 */
public class SoundTracker {

    private static final Int2ObjectArrayMap<SoundInstance> ENTITY_PLAYING_SOUNDS = new Int2ObjectArrayMap<>();
    private static final Map<BlockPos, SoundInstance> PLAYING_BLOCK_SOUNDS = new HashMap<>();
    private static final Int2ObjectArrayMap<AbstractOnlineSoundInstance> ENTITY_ONLINE_SOUNDS = new Int2ObjectArrayMap<>();
    private static final java.util.Set<Integer> PAUSED_ENTITIES = new java.util.HashSet<>();
    private static final Set<String> FAILED_URLS = new HashSet<>();
    private static final Component RADIO = Component.translatable("sound_source." + Etched.MOD_ID + ".radio");
    private static final Logger log = LoggerFactory.getLogger(SoundTracker.class);

    static {
        // TODO(fabric): was NeoForge's ClientPlayerNetworkEvent.LoggingOut
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> FAILED_URLS.clear());
    }

    private static synchronized void setRecordPlayingNearby(CommonLevelAccessor level, BlockPos pos, boolean playing) {
        if (level.getBlockState(pos).is(EtchedTags.RECORD_PLAYERS)) {
            for (LivingEntity livingEntity : level.getEntitiesOfClass(LivingEntity.class, new AABB(pos).inflate(3.0D))) {
                livingEntity.setRecordPlayingNearby(pos, playing);
            }
        }
    }

    /**
     * Retrieves the sound instance for the specified entity id.
     *
     * @param entity The id of the entity to get a sound for
     * @return The sound for that entity
     */
    @Nullable
    public static SoundInstance getEntitySound(int entity) {
        return ENTITY_PLAYING_SOUNDS.get(entity);
    }

    /**
     * Sets the playing sound for the specified entity.
     *
     * @param entity   The id of the entity to play a sound for
     * @param instance The new sound to play or <code>null</code> to stop
     */
    public static void setEntitySound(int entity, @Nullable SoundInstance instance) {
        SoundManager soundManager = Minecraft.getInstance().getSoundManager();
        if (instance == null) {
            SoundInstance old = ENTITY_PLAYING_SOUNDS.remove(entity);
            if (old != null) {
                if (old instanceof StopListeningSound) {
                    ((StopListeningSound) old).stopListening();
                }
                soundManager.stop(old);
            }
        } else {
            ENTITY_PLAYING_SOUNDS.put(entity, instance);
            soundManager.play(instance);
        }
    }

    /**
     * Retrieves the sound currently playing at the specified position.
     *
     * <p>26.1.2 moved vanilla's jukebox song map to {@code LevelEventHandler} and made it private
     * with no public accessor, so Etched keeps its own map of the sounds it started.</p>
     *
     * @param pos The position to get the sound for
     * @return The sound playing at that position or <code>null</code> if nothing is playing
     */
    @Nullable
    public static SoundInstance getBlockSound(BlockPos pos) {
        return PLAYING_BLOCK_SOUNDS.get(pos);
    }

    /**
     * Stops and forgets the sound playing at the specified position, if any.
     *
     * @param pos The position to stop the sound at
     */
    public static void stopBlockSound(BlockPos pos) {
        SoundInstance sound = PLAYING_BLOCK_SOUNDS.remove(pos);
        if (sound == null) {
            return;
        }
        if (sound instanceof StopListeningSound) {
            ((StopListeningSound) sound).stopListening();
        }
        Minecraft.getInstance().getSoundManager().stop(sound);
    }

    /**
     * Creates an online sound for the specified entity.
     *
     * @param url                 The url to play
     * @param title               The title of the record
     * @param entity              The entity to play for
     * @param attenuationDistance The attenuation distance of the sound
     * @param stream              Whether to play a stream or regular file
     * @return A new sound instance
     */
    public static @Nullable AbstractOnlineSoundInstance getEtchedRecord(String url, Component title, Entity entity, int attenuationDistance, boolean stream) {
        if (!TrackData.isValidURL(url) || FAILED_URLS.contains(url)) {
            return null;
        }

        BlockState aboveState = entity.level().getBlockState(entity.blockPosition().above());
        boolean muffled = aboveState.is(BlockTags.WOOL);
        boolean hidden = !aboveState.isAir();

        return new OnlineRecordSoundInstance(url, entity, muffled ? 2.0F : 4.0F, muffled ? attenuationDistance / 2 : attenuationDistance,
                new MusicDownloadListener(title, entity::getX, entity::getY, entity::getZ) {
                    @Override
                    public void onSuccess() {
                        if (!entity.isAlive() || !ENTITY_PLAYING_SOUNDS.containsKey(entity.getId())) {
                            this.clearComponent();
                        } else {
                            if (!hidden && PlayableRecord.canShowMessage(entity.getX(), entity.getY(), entity.getZ())) {
                                Minecraft.getInstance().gui.setNowPlaying(title);
                            }
                        }
                    }

                    @Override
                    public void onFail() {
                        Minecraft.getInstance().gui.setOverlayMessage(Component.translatable("record." + Etched.MOD_ID + ".downloadFail", title), true);
                        FAILED_URLS.add(url);
                    }
                }, stream ? AudioSource.AudioFileType.STREAM : AudioSource.AudioFileType.FILE);
    }

    /**
     * Creates an online sound for the specified entity with the default attenuation distance.
     *
     * @param url    The url to play
     * @param title  The title of the record
     * @param entity The entity to play for
     * @param stream Whether to play a stream or regular file
     * @return A new sound instance
     */
    public static @Nullable AbstractOnlineSoundInstance getEtchedRecord(String url, Component title, Entity entity, boolean stream) {
        return getEtchedRecord(url, title, entity, 16, stream);
    }

    /**
     * Creates an online sound for the specified position.
     *
     * @param url                 The url to play
     * @param title               The title of the record
     * @param level               The level to play the record in
     * @param pos                 The position of the record
     * @param attenuationDistance The attenuation distance of the sound
     * @param type                The type of audio to accept
     * @return A new sound instance
     */
    public static @Nullable AbstractOnlineSoundInstance getEtchedRecord(String url, Component title, CommonLevelAccessor level, BlockPos pos, int attenuationDistance, AudioSource.AudioFileType type) {
        if (!TrackData.isValidURL(url) || FAILED_URLS.contains(url)) {
            return null;
        }

        BlockState aboveState = level.getBlockState(pos.above());
        boolean muffled = aboveState.is(BlockTags.WOOL);
        boolean hidden = !aboveState.isAir();

        return new OnlineRecordSoundInstance(url, pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F, muffled ? 2.0F : 4.0F, muffled ? attenuationDistance / 2 : attenuationDistance,
                new MusicDownloadListener(title, () -> pos.getX() + 0.5, () -> pos.getY() + 0.5, () -> pos.getZ() + 0.5) {
                    @Override
                    public void onSuccess() {
                        if (!PLAYING_BLOCK_SOUNDS.containsKey(pos)) {
                            this.clearComponent();
                        } else {
                            if (!hidden && PlayableRecord.canShowMessage(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5)) {
                                Minecraft.getInstance().gui.setNowPlaying(title);
                            }
                            setRecordPlayingNearby(level, pos, true);
                        }
                    }

                    @Override
                    public void onFail() {
                        Minecraft.getInstance().gui.setOverlayMessage(Component.translatable("record." + Etched.MOD_ID + ".downloadFail", title), true);
                        FAILED_URLS.add(url);
                    }
                }, type);
    }

    /**
     * Creates an online sound for the specified position with the default attenuation distance.
     *
     * @param url   The url to play
     * @param title The title of the record
     * @param level The level to play the record in
     * @param pos   The position of the record
     * @param type  The type of audio to accept
     * @return A new sound instance
     */
    public static @Nullable AbstractOnlineSoundInstance getEtchedRecord(String url, Component title, CommonLevelAccessor level, BlockPos pos, AudioSource.AudioFileType type) {
        return getEtchedRecord(url, title, level, pos, 16, type);
    }

    private static void playRecord(BlockPos pos, SoundInstance sound) {
        PLAYING_BLOCK_SOUNDS.put(pos, sound);
        Minecraft.getInstance().getSoundManager().play(sound);
    }

    private static void playNextRecord(CommonLevelAccessor level, BlockPos pos) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof AlbumJukeboxBlockEntity jukebox)) {
            return;
        }

        jukebox.next();
        playAlbum(jukebox, blockEntity.getBlockState(), level, pos, true);
    }

    public static void playBlockRecord(BlockPos pos, TrackData[] tracks, int track) {
        playBlockRecord(pos, tracks, track, null);
    }

    public static void playBlockRecord(BlockPos pos, TrackData[] tracks, int track, @Nullable UUID storageId) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        if (track >= tracks.length) {
            setRecordPlayingNearby(level, pos, false);
            return;
        }

        TrackData trackData = tracks[track];
        String url = trackData.url();
        if (!TrackData.isValidURL(url) || FAILED_URLS.contains(url)) {
            playBlockRecord(pos, tracks, track + 1, storageId);
            return;
        }

        StopListeningSound sound = StopListeningSound.create(getEtchedRecord(url, trackData.getDisplayName(), level, pos, AudioSource.AudioFileType.FILE), () -> Minecraft.getInstance().execute(() -> {
            if (!PLAYING_BLOCK_SOUNDS.containsKey(pos)) {
                return;
            }
            playBlockRecord(pos, tracks, track + 1, storageId);
        }));
        // TODO(fabric): Sophisticated Core storage sound support was NeoForge-only
        playRecord(pos, sound);
    }

    /**
     * Plays a record stack for an entity.
     *
     * @param record              The record to play
     * @param entityId            The id of the entity to play the record at
     * @param track               The track to play
     * @param attenuationDistance The attenuation distance of the sound
     * @param loop                Whether to loop
     */
    public static void playEntityRecord(ItemStack record, int entityId, int track, int attenuationDistance, boolean loop) {
        playEntityRecord(record, entityId, track, attenuationDistance, loop, null);
    }

    /**
     * Plays a record stack for an entity.
     *
     * @param record              The record to play
     * @param entityId            The id of the entity to play the record at
     * @param track               The track to play
     * @param attenuationDistance The attenuation distance of the sound
     * @param loop                Whether to loop
     */
    public static void playEntityRecord(ItemStack record, int entityId, int track, int attenuationDistance, boolean loop, @Nullable UUID storageId) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        Entity entity = level.getEntity(entityId);
        if (entity == null) {
            return;
        }

        Optional<? extends SoundInstance> sound = PlayableRecord.createEntitySound(record, entity, track, attenuationDistance);
        if (sound.isEmpty()) {
            if (loop && track != 0) {
                playEntityRecord(record, entityId, 0, attenuationDistance, true, storageId);
            }
            return;
        }

        SoundInstance entitySound = ENTITY_PLAYING_SOUNDS.remove(entity.getId());
        if (entitySound != null) {
            if (entitySound instanceof StopListeningSound) {
                ((StopListeningSound) entitySound).stopListening();
            }
            Minecraft.getInstance().getSoundManager().stop(entitySound);
        }

        entitySound = StopListeningSound.create(sound.get(), () -> Minecraft.getInstance().execute(() -> {
            ENTITY_PLAYING_SOUNDS.remove(entityId);
            playEntityRecord(record, entityId, track + 1, attenuationDistance, loop, storageId);
        }));

        // TODO(fabric): Sophisticated Core storage sound support was NeoForge-only
        ENTITY_PLAYING_SOUNDS.put(entityId, entitySound);
        if (sound.get() instanceof AbstractOnlineSoundInstance online) {
            ENTITY_ONLINE_SOUNDS.put(entityId, online);
            if (PAUSED_ENTITIES.contains(entityId)) {
                online.setPaused(true);
            }
        }
        Minecraft.getInstance().getSoundManager().play(entitySound);
    }

    /**
     * Pauses or resumes the streaming sound of an entity. The channel is kept alive, so playback
     * continues exactly where it was paused instead of restarting or seeking.
     *
     * @param entityId The entity whose sound to pause
     * @param paused   Whether the sound should be paused
     */
    public static void setEntityPaused(int entityId, boolean paused) {
        if (paused) {
            PAUSED_ENTITIES.add(entityId);
        } else {
            PAUSED_ENTITIES.remove(entityId);
        }

        SoundInstance instance = ENTITY_PLAYING_SOUNDS.get(entityId);
        if (instance != null) {
            SoundEngine engine = ((SoundManagerAccessor) Minecraft.getInstance().getSoundManager()).etched$getSoundEngine();
            ChannelAccess.ChannelHandle handle = ((SoundEngineAccessor) engine).etched$getInstanceToChannel().get(instance);
            if (handle != null) {
                // Pausing the OpenAL source is instant and keeps the exact playback position.
                handle.execute(channel -> {
                    if (paused) {
                        channel.pause();
                    } else {
                        channel.unpause();
                    }
                });
                return;
            }
        }

        AbstractOnlineSoundInstance sound = ENTITY_ONLINE_SOUNDS.get(entityId);
        if (sound != null) {
            sound.setPaused(paused);
        }
    }

    public static boolean isEntityPaused(int entityId) {
        return PAUSED_ENTITIES.contains(entityId);
    }

    public static void playEntityRecord(ItemStack record, int entityId, int track, boolean loop) {
        SoundTracker.playEntityRecord(record, entityId, track, 16, loop);
    }

    /**
     * Plays a record stack for an entity with a boombox.
     *
     * @param entityId The id of the entity to play the record at
     * @param record   The record to play
     */
    public static void playBoombox(int entityId, ItemStack record) {
        setEntitySound(entityId, null);
        if (!record.isEmpty()) {
            playEntityRecord(record, entityId, 0, 8, true);
        }
    }

    /**
     * Plays the records on an album jukebox in order.
     *
     * @param url   The URL of the stream
     * @param state The block state of the radio
     * @param level The level to play records in
     * @param pos   The position of the jukebox
     */
    public static void playRadio(@Nullable String url, BlockState state, CommonLevelAccessor level, BlockPos pos) {
        SoundInstance soundInstance = PLAYING_BLOCK_SOUNDS.get(pos);
        if (soundInstance != null) {
            stopBlockSound(pos);
            setRecordPlayingNearby(level, pos, false);
        }

        if (FAILED_URLS.contains(url)) {
            return;
        }
        if (!state.hasProperty(RadioBlock.POWERED) || state.getValue(RadioBlock.POWERED)) { // Something must already be playing since it would otherwise be -1 and a change would occur
            return;
        }

        if (TrackData.isValidURL(url)) {
            AbstractOnlineSoundInstance record = getEtchedRecord(url, RADIO, level, pos, 8, AudioSource.AudioFileType.BOTH);
            record.setLoop(true); // If the sound is a file, then just continue looping that specific track
            playRecord(pos, record); // Get the new block state
        }
    }

    /**
     * Plays the records on an album jukebox in order.
     *
     * @param jukebox The jukebox to play records
     * @param level   The level to play records in
     * @param pos     The position of the jukebox
     * @param force   Whether to force the jukebox to play
     */
    public static void playAlbum(AlbumJukeboxBlockEntity jukebox, BlockState state, CommonLevelAccessor level, BlockPos pos, boolean force) {
        if (!state.hasProperty(AlbumJukeboxBlock.POWERED) || !state.getValue(AlbumJukeboxBlock.POWERED) && !force &&
                !jukebox.recalculatePlayingIndex(false)) {// Something must already be playing since it would otherwise be -1 and a change would occur
            return;
        }

        SoundInstance soundInstance = PLAYING_BLOCK_SOUNDS.get(pos);
        if (soundInstance != null) {
            stopBlockSound(pos);
            setRecordPlayingNearby(level, pos, false);
        }

        if (state.getValue(AlbumJukeboxBlock.POWERED)) {
            jukebox.stopPlaying();
        }

        if (jukebox.getPlayingIndex() < 0) {// Nothing can be played inside the jukebox
            return;
        }

        ItemStack disc = jukebox.getItem(jukebox.getPlayingIndex());
        int trackCount = PlayableRecord.getTrackCount(level.registryAccess(), disc);
        int track = jukebox.getTrack() < 0 || jukebox.getTrack() >= trackCount ? 0 : jukebox.getTrack();

        PlayableRecord.createBlockSound(disc, level, pos, track).ifPresent(sound -> {
            playRecord(pos, StopListeningSound.create(sound, () -> Minecraft.getInstance().execute(() -> playNextRecord(level, pos))));
            setRecordPlayingNearby(level, pos, true);
        });
    }

    private static abstract class MusicDownloadListener implements DownloadProgressListener {

        private final Component title;
        private final DoubleSupplier x;
        private final DoubleSupplier y;
        private final DoubleSupplier z;
        private final BlockPos.MutableBlockPos pos;
        private float size;
        private Component requesting;

        protected MusicDownloadListener(Component title, DoubleSupplier x, DoubleSupplier y, DoubleSupplier z) {
            this.title = title;
            this.x = x;
            this.y = y;
            this.z = z;
            this.pos = new BlockPos.MutableBlockPos();
        }

        private BlockPos.MutableBlockPos getPos() {
            return this.pos.set(this.x.getAsDouble(), this.y.getAsDouble(), this.z.getAsDouble());
        }

        private void setComponent(Component text) {
            Minecraft client = Minecraft.getInstance();
            if (client.level == null || !client.level.getBlockState(this.getPos().move(Direction.UP)).isAir() ||
                    !PlayableRecord.canShowMessage(this.x.getAsDouble(), this.y.getAsDouble(), this.z.getAsDouble())) {
                return;
            }
            client.gui.setOverlayMessage(text, true);
        }

        protected void clearComponent() {
            // TODO(fabric): 26.1.2 has no public API to read or shorten the overlay message timer.
            // The download message simply expires on its own after its regular 60 tick lifetime.
        }

        @Override
        public void progressStartRequest(Component component) {
            this.requesting = component;
            this.setComponent(component);
        }

        @Override
        public void progressStartDownload(float size) {
            this.size = size;
            this.requesting = null;
            this.progressStagePercentage(0);
        }

        @Override
        public void progressStagePercentage(int percentage) {
            if (this.requesting != null) {
                this.setComponent(this.requesting.copy().append(" " + percentage + "%"));
            } else if (this.size != 0) {
                this.setComponent(Component.translatable("record." + Etched.MOD_ID + ".downloadProgress", String.format(Locale.ROOT, "%.2f", percentage / 100.0F * this.size),
                        String.format(Locale.ROOT, "%.2f", this.size), this.title));
            }
        }

        @Override
        public void progressStartLoading() {
            this.requesting = null;
            this.setComponent(Component.translatable("record." + Etched.MOD_ID + ".loading", this.title));
        }

        @Override
        public void onFail() {
            Minecraft.getInstance().gui.setOverlayMessage(Component.translatable("record." + Etched.MOD_ID + ".downloadFail", this.title), true);
        }
    }
}
