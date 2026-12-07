package gg.moonflower.etched.api.sound.stream;

import net.minecraft.client.sounds.AudioStream;
import org.lwjgl.BufferUtils;

import javax.sound.sampled.AudioFormat;
import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Pauses streaming audio by feeding the engine silence while the underlying stream is left untouched.
 *
 * <p>Because nothing is consumed from the source while paused, resuming continues exactly where the
 * playback stopped - no restarting and no seeking (which is what produced the crackle/white noise).</p>
 */
public class PausableAudioStream implements AudioStream {

    private final AudioStream delegate;
    private volatile boolean paused;

    public PausableAudioStream(AudioStream delegate) {
        this.delegate = delegate;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    @Override
    public AudioFormat getFormat() {
        return this.delegate.getFormat();
    }

    @Override
    public ByteBuffer read(int size) throws IOException {
        if (this.paused) {
            // Zero-filled buffer = silence; the source is not advanced.
            return BufferUtils.createByteBuffer(Math.max(1, size));
        }
        return this.delegate.read(size);
    }

    @Override
    public void close() throws IOException {
        this.delegate.close();
    }
}
