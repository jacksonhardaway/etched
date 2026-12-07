package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.entity.MinecartJukebox;
import gg.moonflower.etched.core.Etched;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class EtchedEntities {

    public static final RegistryEntry<EntityType<MinecartJukebox>> JUKEBOX_MINECART = RegistryEntry.register(BuiltInRegistries.ENTITY_TYPE, "jukebox_minecart",
            () -> EntityType.Builder.<MinecartJukebox>of(MinecartJukebox::new, MobCategory.MISC)
                    .sized(0.98F, 0.7F)
                    .clientTrackingRange(8)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Etched.etchedPath("jukebox_minecart"))));

    public static void register() {
    }
}
