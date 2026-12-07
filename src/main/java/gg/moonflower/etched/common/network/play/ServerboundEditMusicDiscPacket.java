package gg.moonflower.etched.common.network.play;

import gg.moonflower.etched.core.Etched;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Sent when the player edits an etched music disc.
 *
 * @param slot                The hotbar slot the disc is in (or 40 for the offhand)
 * @param title               The new track title
 * @param discColor           The new colour of the disc itself (0xRRGGBB)
 * @param labelPrimaryColor   The new primary label colour (0xRRGGBB)
 * @param labelSecondaryColor The new secondary label colour (0xRRGGBB)
 */
public record ServerboundEditMusicDiscPacket(int slot, String title, int discColor, int labelPrimaryColor, int labelSecondaryColor) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ServerboundEditMusicDiscPacket> TYPE = new CustomPacketPayload.Type<>(Etched.etchedPath("edit_music_disc"));
    public static final StreamCodec<FriendlyByteBuf, ServerboundEditMusicDiscPacket> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT,
            ServerboundEditMusicDiscPacket::slot,
            ByteBufCodecs.stringUtf8(128),
            ServerboundEditMusicDiscPacket::title,
            ByteBufCodecs.INT,
            ServerboundEditMusicDiscPacket::discColor,
            ByteBufCodecs.INT,
            ServerboundEditMusicDiscPacket::labelPrimaryColor,
            ByteBufCodecs.INT,
            ServerboundEditMusicDiscPacket::labelSecondaryColor,
            ServerboundEditMusicDiscPacket::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
