package gg.moonflower.etched.client.render.item;

import com.mojang.blaze3d.platform.NativeImage;
import gg.moonflower.etched.core.Etched;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;

import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/**
 * Loads and owns the album cover overlay image that is composited over downloaded album artwork.
 * <p>
 * TODO(fabric): 26.1 removed {@code BlockEntityWithoutLevelRenderer}, {@code BakedModel},
 * {@code ModelIdentifier}, {@code ItemModelGenerator}, {@code BlockModel.fromString} and the whole
 * runtime model baking path this class used to build a baked model per album cover (from an
 * in-memory {@link NativeImage} or a model registered as an additional model). Faithfully porting it
 * requires resources that do not exist in this port yet:
 * <ul>
 *     <li>{@code assets/etched/items/album_cover.json} declaring a {@code minecraft:special} model,</li>
 *     <li>a custom {@link net.minecraft.client.renderer.special.SpecialModelRenderer} registered
 *     through a Fabric {@code ModelLoadingPlugin} that reads the {@code AlbumCoverComponent} from the
 *     {@link net.minecraft.world.item.ItemStack} and renders the cover texture on a flat quad, plus</li>
 *     <li>a way to hand the dynamically generated textures to that renderer (the old code registered a
 *     {@code DynamicTexture} in the {@code TextureManager} and baked a quad list around it).</li>
 * </ul>
 * Until then album cover items fall back to their regular item model and this class only maintains the
 * overlay image (still required to composite downloaded covers in {@code AlbumCoverCache}) and the model
 * ids used by the client initializer.
 *
 * @author Ocelot
 */
public class AlbumCoverItemRenderer implements IdentifiableResourceReloadListener {

    public static final AlbumCoverItemRenderer INSTANCE = new AlbumCoverItemRenderer();
    public static final String FOLDER_NAME = "item/" + Etched.MOD_ID + "_album_cover";

    public static final Identifier BLANK_ALBUM_COVER = Etched.etchedPath(FOLDER_NAME + "/blank");
    public static final Identifier DEFAULT_ALBUM_COVER = Etched.etchedPath(FOLDER_NAME + "/default");
    private static final Identifier ALBUM_COVER_OVERLAY = Etched.etchedPath("textures/item/album_cover_overlay.png");

    private final NativeImage fallbackOverlay;
    private volatile CoverData data;

    static {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> INSTANCE.close());
    }

    private AlbumCoverItemRenderer() {
        this.fallbackOverlay = createFallbackOverlay();
        this.data = null;
    }

    /**
     * @return The image used as the overlay for album covers
     */
    public static NativeImage getOverlayImage() {
        CoverData data = INSTANCE.data;
        return data != null ? data.overlay : INSTANCE.fallbackOverlay;
    }

    private static NativeImage createFallbackOverlay() {
        NativeImage nativeImage = new NativeImage(16, 16, false);
        for (int k = 0; k < 16; ++k) {
            for (int l = 0; l < 16; ++l) {
                if (k < 8 ^ l < 8) {
                    nativeImage.setPixel(l, k, 0xFF807880);
                } else {
                    nativeImage.setPixel(l, k, 0xFF000000);
                }
            }
        }

        nativeImage.untrack();
        return nativeImage;
    }

    private static NativeImage getCoverOverlay(ResourceManager resourceManager) {
        try {
            try (InputStream stream = resourceManager.getResourceOrThrow(AlbumCoverItemRenderer.ALBUM_COVER_OVERLAY).open()) {
                return NativeImage.read(stream);
            }
        } catch (IOException e) {
            Etched.LOGGER.error("Failed to load album cover overlay", e);
            return createFallbackOverlay();
        }
    }

    private void close() {
        CoverData data = this.data;
        this.data = null;
        if (data != null) {
            data.close();
        }
    }

    @Override
    public CompletableFuture<Void> reload(PreparableReloadListener.SharedState currentReload, Executor backgroundExecutor, PreparableReloadListener.PreparationBarrier preparationBarrier, Executor gameExecutor) {
        ResourceManager resourceManager = currentReload.resourceManager();
        return CompletableFuture.supplyAsync(() -> new CoverData(getCoverOverlay(resourceManager)), backgroundExecutor)
                .thenCompose(preparationBarrier::wait)
                .thenAcceptAsync(data -> {
                    CoverData old = this.data;
                    this.data = data;
                    if (old != null && old != data) {
                        old.close();
                    }
                }, gameExecutor);
    }

    @Override
    public Identifier getFabricId() {
        return Etched.etchedPath("album_cover_overlay");
    }

    @Override
    public String getName() {
        return "Etched Album Cover Overlay";
    }

    private static class CoverData {

        private final NativeImage overlay;

        private CoverData(NativeImage overlay) {
            this.overlay = overlay;
        }

        public void close() {
            this.overlay.close();
        }
    }
}
