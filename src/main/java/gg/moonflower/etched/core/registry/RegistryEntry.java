package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.core.Etched;
import net.minecraft.core.Registry;

import java.util.function.Supplier;

/**
 * Minimal replacement for NeoForge's {@code DeferredHolder}/{@code DeferredItem} holders.
 * Registration happens immediately and the holder simply exposes the created value.
 */
public final class RegistryEntry<T> implements Supplier<T> {

    private final T value;

    private RegistryEntry(T value) {
        this.value = value;
    }

    @SuppressWarnings("unchecked")
    public static <T> RegistryEntry<T> register(Registry<?> registry, String name, Supplier<T> factory) {
        T value = factory.get();
        Registry.register((Registry<T>) registry, Etched.etchedPath(name), value);
        return new RegistryEntry<>(value);
    }

    @Override
    public T get() {
        return this.value;
    }
}
