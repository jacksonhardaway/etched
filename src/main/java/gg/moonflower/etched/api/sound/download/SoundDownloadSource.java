package gg.moonflower.etched.api.sound.download;

import com.google.gson.JsonParseException;
import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.api.util.DownloadProgressListener;
import gg.moonflower.etched.core.Etched;
import net.minecraft.SharedConstants;
import net.minecraft.WorldVersion;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jspecify.annotations.Nullable;

import java.io.IOException;
import java.net.Proxy;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * A source for audio to download from besides a direct URL.
 *
 * @author Ocelot
 * @since 2.0.0
 */
public interface SoundDownloadSource {

    Component RESOLVING_TRACKS = Component.translatable("record." + Etched.MOD_ID + ".resolvingTracks");

    /**
     * @return The vanilla Minecraft download headers
     */
    static Map<String, String> getDownloadHeaders() {
        Map<String, String> map = new HashMap<>();
        WorldVersion version = SharedConstants.getCurrentVersion();
        map.put("X-Minecraft-Version", version.name());
        map.put("X-Minecraft-Version-ID", version.id());
        map.put("X-Minecraft-Pack-Format", String.valueOf(version.packVersion(PackType.CLIENT_RESOURCES).major()));
        map.put("User-Agent", "Minecraft Java/" + version.name());
        return map;
    }

    /**
     * Resolves the streaming URL for the specified track.
     *
     * @param url              The URL to the track or album
     * @param progressListener The listener for net status
     * @param proxy            The internet proxy
     * @return The URL to the audio file
     * @throws IOException        If any error occurs with requests
     * @throws URISyntaxException If any urls are malformed
     * @throws JsonParseException If any error occurs when parsing
     */
    Collection<URL> resolveUrl(String url, @Nullable DownloadProgressListener progressListener, Proxy proxy) throws IOException, URISyntaxException, JsonParseException;

    /**
     * Resolves the artist and title for the specified track. If the more than one tracks are returned, the first data will be treated as the album data.
     *
     * @param url              The URL to the track or album
     * @param progressListener The listener for net status
     * @param proxy            The internet proxy
     * @return The artist and title in a pair
     * @throws IOException        If any error occurs with requests
     * @throws URISyntaxException If any urls are malformed
     * @throws JsonParseException If any error occurs when parsing
     */
    Collection<TrackData> resolveTracks(String url, @Nullable DownloadProgressListener progressListener, Proxy proxy) throws IOException, URISyntaxException, JsonParseException;

    /**
     * Resolves the input stream to the cover for the specified album.
     *
     * @param url              The URL to the album
     * @param progressListener The listener for net status
     * @param proxy            The internet proxy
     * @return A stream to the track or <code>{@link Optional#empty()}</code> if there is no cover
     * @throws IOException        If any error occurs with requests
     * @throws URISyntaxException If any urls are malformed
     */
    Optional<String> resolveAlbumCover(String url, @Nullable DownloadProgressListener progressListener, Proxy proxy, ResourceManager resourceManager) throws IOException, URISyntaxException, JsonParseException;

    /**
     * Checks to see if the specified URL is for this source.
     *
     * @param url The URL to go to
     * @return Whether that URL is valid
     */
    boolean isValidUrl(String url);

    /**
     * Checks to see if the specified URL should be stored in the temporary cache.
     *
     * @param url The URL to check
     * @return <code>true</code> if the sound should be placed in the temporary folder or <code>false</code> to place it in the minecraft folder
     */
    boolean isTemporary(String url);

    /**
     * @return The name of this API source
     */
    String getApiName();

    /**
     * Retrieves the special "brand" text for this source.
     *
     * @param url The URL being queried
     * @return The text to display as the brand or nothing
     */
    default Optional<Component> getBrandText(String url) {
        return Optional.empty();
    }
}
