package gg.moonflower.etched.client.render;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MinecartRenderer;

/**
 * Renders the jukebox minecart using the standard minecart model with the mod's own model layer.
 * <p>
 * The 26.1 renderer hierarchy no longer generics over the entity type ({@code MinecartRenderer} is now
 * bound to {@code AbstractMinecart}/{@code MinecartRenderState}), so this class is no longer generic.
 */
public class JukeboxMinecartRenderer extends MinecartRenderer {

    public JukeboxMinecartRenderer(EntityRendererProvider.Context context) {
        super(context, EtchedModelLayers.JUKEBOX_MINECART);
    }
}
