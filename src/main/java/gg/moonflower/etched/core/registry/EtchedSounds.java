package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.core.Etched;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class EtchedSounds {

    public static final RegistryEntry<SoundEvent> UI_ETCHER_TAKE_RESULT = registerSound("ui.etching_table.take_result");

    private static RegistryEntry<SoundEvent> registerSound(String id) {
        return RegistryEntry.register(BuiltInRegistries.SOUND_EVENT, id, () -> SoundEvent.createVariableRangeEvent(Etched.etchedPath(id)));
    }

    public static void register() {
    }
}
