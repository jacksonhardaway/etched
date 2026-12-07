package gg.moonflower.etched.common.component;

import com.mojang.serialization.Codec;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

import java.util.UUID;

/**
 * Records which player etched a disc. Only that player may rename/recolour it.
 *
 * <p>Discs created before this component existed have no owner and stay editable by anyone.</p>
 */
public record OwnerComponent(UUID owner) {

    public static final Codec<OwnerComponent> CODEC = UUIDUtil.CODEC.xmap(OwnerComponent::new, OwnerComponent::owner);
    public static final StreamCodec<RegistryFriendlyByteBuf, OwnerComponent> STREAM_CODEC = StreamCodec.of(
            (buffer, value) -> buffer.writeUUID(value.owner()),
            buffer -> new OwnerComponent(buffer.readUUID()));
}
