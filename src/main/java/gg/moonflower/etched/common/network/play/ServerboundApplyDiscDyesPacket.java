package gg.moonflower.etched.common.network.play;

import gg.moonflower.etched.core.Etched;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent when the player confirms the disc editor: applies the dyes in the editor slots and consumes them.
 *
 * @param discSlot The hotbar slot the disc is in (40 for the offhand)
 */
public record ServerboundApplyDiscDyesPacket(int discSlot) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ServerboundApplyDiscDyesPacket> TYPE = new CustomPacketPayload.Type<>(Etched.etchedPath("apply_disc_dyes"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundApplyDiscDyesPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ServerboundApplyDiscDyesPacket::discSlot,
            ServerboundApplyDiscDyesPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
