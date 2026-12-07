package gg.moonflower.etched.core.mixin.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.color.item.ItemTintSources;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * Gives mods access to the item tint source id mapper so Etched can register its own tint type
 * (26.1 replaced the old Java colour-provider API with data driven tint sources).
 */
@Mixin(ItemTintSources.class)
public interface ItemTintSourcesAccessor {

    @Accessor("ID_MAPPER")
    static ExtraCodecs.LateBoundIdMapper<Identifier, MapCodec<? extends ItemTintSource>> etched$idMapper() {
        throw new AssertionError();
    }
}
