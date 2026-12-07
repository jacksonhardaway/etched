package gg.moonflower.etched.api.sound;

import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.api.sound.source.AudioSource;
import gg.moonflower.etched.api.sound.stream.MonoWrapper;
import gg.moonflower.etched.api.sound.stream.PausableAudioStream;
import gg.moonflower.etched.api.sound.stream.RawAudioStream;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import gg.moonflower.etched.api.util.Mp3InputStream;
import gg.moonflower.etched.api.util.WaveDataReader;
import gg.moonflower.etched.client.sound.EmptyAudioStream;
import gg.moonflower.etched.client.sound.SoundCache;
import gg.moonflower.etched.core.Etched;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.*;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Util;
import net.minecraft.util.valueproviders.ConstantFloat;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jspecify.annotations.Nullable;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.UnsupportedAudioFileException;
import java.io.BufferedInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * @author Ocelot
 */
public class AbstractOnlineSoundInstance extends AbstractSoundInstance {

    private static final Logger LOGGER = LogManager.getLogger();

    private final String url;
    private final String subtitle;
    private final int attenuationDistance;
    private final DownloadProgressListener progressListener;
    private final AudioSource.AudioFileType type;
    private final boolean stereo;
    private volatile boolean paused;
    private volatile PausableAudioStream pausable;

    public AbstractOnlineSoundInstance(String url, @Nullable String subtitle, int attenuationDistance, SoundSource source, DownloadProgressListener progressListener, AudioSource.AudioFileType type, boolean stereo) {
        super(Etched.etchedPath(DigestUtils.sha1Hex(url)), source, SoundInstance.createUnseededRandom());
        this.url = url;
        this.subtitle = subtitle;
        this.attenuationDistance = attenuationDistance;
        this.progressListener = progressListener;
        this.type = type;
        this.stereo = Etched.CLIENT_CONFIG.forceStereo.get() || stereo;
    }

    private static AudioStream getStream(AudioStream stream, Sound sound) {
        return sound instanceof SoundStreamModifier ? ((SoundStreamModifier) sound).modifyStream(stream) : new MonoWrapper(stream);
    }

    @Override
    public WeighedSoundEvents resolve(SoundManager soundManager) {
        WeighedSoundEvents weighedSoundEvents = new WeighedSoundEvents(this.getIdentifier(), this.subtitle);
        weighedSoundEvents.addSound(new OnlineSound(this.getIdentifier(), this.url, this.attenuationDistance, this.progressListener, this.type, this.stereo));
        this.sound = weighedSoundEvents.getSound(this.random);
        return weighedSoundEvents;
    }

    /**
     * Pauses or resumes the underlying audio stream. Resuming continues exactly where it stopped.
     */
    public void setPaused(boolean paused) {
        this.paused = paused;
        PausableAudioStream stream = this.pausable;
        if (stream != null) {
            stream.setPaused(paused);
        }
    }

    public AbstractOnlineSoundInstance setLoop(boolean loop) {
        this.looping = loop;
        return this;
    }

    /**
     * 26.1.2 (Fabric sound API v1) replaced {@code SoundInstance#getStream(SoundBufferLibrary, Sound, boolean)}
     * with {@code FabricSoundInstance#getAudioStream(SoundBufferLibrary, Identifier, boolean)}.
     * That interface is added to {@link SoundInstance} by a Fabric mixin at runtime, so there is no
     * {@code @Override} to check against at compile time.
     */
    public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary loader, Identifier soundId, boolean repeatInstantly) {
        return this.loadAudioStream(loader, soundId, repeatInstantly).thenApply(stream -> {
            PausableAudioStream pausableStream = new PausableAudioStream(stream);
            pausableStream.setPaused(this.paused);
            this.pausable = pausableStream;
            return pausableStream;
        });
    }

    private CompletableFuture<AudioStream> loadAudioStream(SoundBufferLibrary loader, Identifier soundId, boolean repeatInstantly) {
        if (TrackData.isLocalSound(this.url)) {
            Identifier name = Identifier.tryParse(this.url);
            if (name != null) {
                WeighedSoundEvents weighedSoundEvents = Minecraft.getInstance().getSoundManager().getSoundEvent(name);
                if (weighedSoundEvents == null) {
                    return CompletableFuture.failedFuture(new FileNotFoundException("Unable to play unknown soundEvent: " + name));
                }

                return loader.getStream(weighedSoundEvents.getSound(this.random).getPath(), repeatInstantly).thenApply(MonoWrapper::new).handleAsync((stream, throwable) -> {
                    if (throwable != null) {
                        LOGGER.error("Failed to load audio from client: {}", this.url, throwable);
                        this.progressListener.onFail();
                        return EmptyAudioStream.INSTANCE;
                    }
                    this.progressListener.onSuccess();
                    return stream;
                }, Util.nonCriticalIoPool());
            }
        }

        return SoundCache.getAudioStream(this.url, this.progressListener, this.type).thenCompose(AudioSource::openStream).thenApplyAsync(stream -> {
            this.progressListener.progressStartLoading();
            try {
                InputStream is = new BufferedInputStream(stream);
                assert is.markSupported();
                is.mark(8192);

                // Try loading as OGG
                try {
                    return getStream(repeatInstantly ? new LoopingAudioStream(JOrbisAudioStream::new, is) : new JOrbisAudioStream(is), this.sound);
                } catch (Exception e) {
                    is.reset();

                    // Try loading as WAV
                    try {
                        AudioInputStream ais = WaveDataReader.getAudioInputStream(is);
                        AudioFormat format = ais.getFormat();
                        return getStream(repeatInstantly ? new LoopingAudioStream(input -> new RawAudioStream(format, input), ais) : new RawAudioStream(format, ais), this.sound);
                    } catch (Exception e1) {
                        is.reset();

                        // Try loading as MP3
                        try {
                            Mp3InputStream mp3InputStream = new Mp3InputStream(is);
                            return getStream(repeatInstantly ? new LoopingAudioStream(input -> new RawAudioStream(mp3InputStream.getFormat(), input), mp3InputStream) : new RawAudioStream(mp3InputStream.getFormat(), mp3InputStream), this.sound);
                        } catch (Exception e2) {
                            UnsupportedAudioFileException cause = new UnsupportedAudioFileException("Could not load as OGG, WAV, OR MP3");

                            try {
                                is.close();
                            } catch (Exception e3) {
                                // Pass the exception along
                                cause.addSuppressed(e3);
                            }

                            cause.addSuppressed(e);
                            cause.addSuppressed(e1);
                            cause.addSuppressed(e2);
                            throw new CompletionException(cause);
                        }
                    }
                }
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        }, Util.nonCriticalIoPool()).handleAsync((stream, throwable) -> {
            if (throwable != null) {
                if (throwable instanceof CompletionException e) {
                    throwable = e.getCause();
                }

                LOGGER.error("Failed to load audio from url: {}", this.url, throwable);
                this.progressListener.onFail();
                return EmptyAudioStream.INSTANCE;
            }
            this.progressListener.onSuccess();
            return stream;
        }, Util.nonCriticalIoPool());
    }

    public static class OnlineSound extends Sound implements SoundStreamModifier {

        private final String url;
        private final DownloadProgressListener progressListener;
        private final AudioSource.AudioFileType type;
        private final boolean stereo;

        public OnlineSound(Identifier location, String url, int attenuationDistance, DownloadProgressListener progressListener, AudioSource.AudioFileType type, boolean stereo) {
            super(location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Type.FILE, true, false, attenuationDistance);
            this.url = url;
            this.progressListener = progressListener;
            this.type = type;
            this.stereo = stereo;
        }

        public String getURL() {
            return this.url;
        }

        public DownloadProgressListener getProgressListener() {
            return this.progressListener;
        }

        public AudioSource.AudioFileType getAudioFileType() {
            return this.type;
        }

        @Override
        public AudioStream modifyStream(AudioStream stream) {
            return this.stereo ? stream : new MonoWrapper(stream);
        }
    }
}
