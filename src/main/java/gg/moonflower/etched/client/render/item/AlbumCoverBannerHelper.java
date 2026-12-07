package gg.moonflower.etched.client.render.item;

import com.mojang.blaze3d.platform.NativeImage;
import gg.moonflower.etched.core.Etched;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Optional;

final class AlbumCoverBannerHelper {
    private static final int MAX_PATTERNS = 16;

    private AlbumCoverBannerHelper() {
    }

    static Optional<NativeImage> createBannerCoverImage(
            ResourceManager resourceManager,
            @Nullable DyeColor baseColor,
            @Nullable BannerPatternLayers patterns
    ) {
        if (baseColor == null && (patterns == null || patterns.layers().isEmpty())) {
            return Optional.empty();
        }

        ResourceLocation baseLocation = toTextureLocation(Sheets.BANNER_BASE.texture());
        try (NativeImage baseImage = readImage(resourceManager, baseLocation)) {
            if (baseImage == null) {
                return Optional.empty();
            }

            int baseW = baseImage.getWidth();
            int baseH = baseImage.getHeight();
            // Exact center square of the 20x40 banner front face: u=[1..21), v=[11..31) on a 64x64 sheet.
            int cropX = Math.max(0, baseW / 64);
            int cropY = Math.max(0, (baseH * 11) / 64);
            int cropSize = Math.max(1, (baseW * 20) / 64);

            try (NativeImage composite = new NativeImage(NativeImage.Format.RGBA, cropSize, cropSize, false)) {
                int baseTint = FastColor.ABGR32.fromArgb32((baseColor != null ? baseColor : DyeColor.WHITE).getTextureDiffuseColor());
                int baseTintR = FastColor.ABGR32.red(baseTint);
                int baseTintG = FastColor.ABGR32.green(baseTint);
                int baseTintB = FastColor.ABGR32.blue(baseTint);

                for (int y = 0; y < cropSize; y++) {
                    int sy = Math.min(cropY + y, baseH - 1);
                    for (int x = 0; x < cropSize; x++) {
                        int sx = Math.min(cropX + x, baseW - 1);
                        int pixel = baseImage.getPixelRGBA(sx, sy);
                        int r = FastColor.ABGR32.red(pixel) * baseTintR / 255;
                        int g = FastColor.ABGR32.green(pixel) * baseTintG / 255;
                        int b = FastColor.ABGR32.blue(pixel) * baseTintB / 255;
                        composite.setPixelRGBA(x, y, FastColor.ABGR32.color(255, b, g, r));
                    }
                }

                if (patterns != null) {
                    List<BannerPatternLayers.Layer> layers = patterns.layers();
                    int limit = Math.min(MAX_PATTERNS, layers.size());
                    for (int i = 0; i < limit; i++) {
                        BannerPatternLayers.Layer layer = layers.get(i);
                        ResourceLocation patternLocation = toTextureLocation(Sheets.getBannerMaterial(layer.pattern()).texture());
                        try (NativeImage patternImage = readImage(resourceManager, patternLocation)) {
                            if (patternImage == null) {
                                continue;
                            }
                            blendLayer(composite, patternImage, layer.color(), baseW, baseH, cropX, cropY, cropSize);
                        }
                    }
                }

                return Optional.of(frameSleeve(composite));
            }
        } catch (IOException e) {
            Etched.LOGGER.error("Failed to build banner album cover texture", e);
            return Optional.empty();
        }
    }

    private static NativeImage frameSleeve(NativeImage bannerSquare) {
        int inner = bannerSquare.getWidth();
        int scale = Math.max(1, inner / 20);
        int margin = scale;
        int rim = scale;
        int inset = margin + rim;
        int size = inner + inset * 2; // 24x24 for standard 64x64 banner textures

        NativeImage out = new NativeImage(NativeImage.Format.RGBA, size, size, true);
        int sleeveEnd = size - margin;

        for (int y = margin; y < sleeveEnd; y++) {
            for (int x = margin; x < sleeveEnd; x++) {
                boolean inTopRim = y < inset;
                boolean inLeftRim = x < inset;
                boolean inBottomRim = y >= sleeveEnd - rim;
                boolean inRightRim = x >= sleeveEnd - rim;

                // Rounded 1px corners matching album_cover_overlay.png
                if ((inTopRim || inBottomRim) && (inLeftRim || inRightRim)) {
                    continue;
                }

                int bx = Math.min(Math.max(x - inset, 0), inner - 1);
                int by = Math.min(Math.max(y - inset, 0), inner - 1);
                int pixel = bannerSquare.getPixelRGBA(bx, by);

                int shade = 255;
                if (inBottomRim || inRightRim) {
                    shade = 174;
                } else if (inTopRim || inLeftRim) {
                    shade = 208;
                }

                int r = FastColor.ABGR32.red(pixel) * shade / 255;
                int g = FastColor.ABGR32.green(pixel) * shade / 255;
                int b = FastColor.ABGR32.blue(pixel) * shade / 255;
                out.setPixelRGBA(x, y, FastColor.ABGR32.color(255, b, g, r));
            }
        }
        return out;
    }

    private static void blendLayer(
            NativeImage dst,
            NativeImage src,
            DyeColor color,
            int baseW,
            int baseH,
            int cropX,
            int cropY,
            int cropSize
    ) {
        int srcW = src.getWidth();
        int srcH = src.getHeight();
        int tint = FastColor.ABGR32.fromArgb32(color.getTextureDiffuseColor());
        int tintR = FastColor.ABGR32.red(tint);
        int tintG = FastColor.ABGR32.green(tint);
        int tintB = FastColor.ABGR32.blue(tint);

        for (int y = 0; y < cropSize; y++) {
            int sy = Math.min((cropY + y) * srcH / baseH, srcH - 1);
            for (int x = 0; x < cropSize; x++) {
                int sx = Math.min((cropX + x) * srcW / baseW, srcW - 1);
                int srcPixel = src.getPixelRGBA(sx, sy);
                int alpha = FastColor.ABGR32.alpha(srcPixel);
                if (alpha == 0) {
                    continue;
                }

                int sr = FastColor.ABGR32.red(srcPixel) * tintR / 255;
                int sg = FastColor.ABGR32.green(srcPixel) * tintG / 255;
                int sb = FastColor.ABGR32.blue(srcPixel) * tintB / 255;

                int dstPixel = dst.getPixelRGBA(x, y);
                int dr = FastColor.ABGR32.red(dstPixel);
                int dg = FastColor.ABGR32.green(dstPixel);
                int db = FastColor.ABGR32.blue(dstPixel);

                int invAlpha = 255 - alpha;
                int outR = (sr * alpha + dr * invAlpha) / 255;
                int outG = (sg * alpha + dg * invAlpha) / 255;
                int outB = (sb * alpha + db * invAlpha) / 255;
                dst.setPixelRGBA(x, y, FastColor.ABGR32.color(255, outB, outG, outR));
            }
        }
    }

    private static ResourceLocation toTextureLocation(ResourceLocation spriteId) {
        return spriteId.withPath(path -> "textures/" + path + ".png");
    }

    @Nullable
    private static NativeImage readImage(ResourceManager resourceManager, ResourceLocation location) throws IOException {
        Optional<Resource> resource = resourceManager.getResource(location);
        if (resource.isEmpty()) {
            return null;
        }
        try (InputStream stream = resource.get().open()) {
            return NativeImage.read(NativeImage.Format.RGBA, stream);
        }
    }
}
