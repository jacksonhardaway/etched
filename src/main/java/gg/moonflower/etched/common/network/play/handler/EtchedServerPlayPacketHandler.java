package gg.moonflower.etched.common.network.play.handler;

import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.common.component.MusicTrackComponent;
import gg.moonflower.etched.common.component.OwnerComponent;
import gg.moonflower.etched.common.menu.AlbumJukeboxMenu;
import gg.moonflower.etched.common.menu.UrlMenu;
import gg.moonflower.etched.common.menu.EditMusicDiscMenu;
import gg.moonflower.etched.common.network.play.ServerboundApplyDiscDyesPacket;
import gg.moonflower.etched.common.network.play.ServerboundEditMusicDiscPacket;
import gg.moonflower.etched.common.network.play.ServerboundEditMusicLabelPacket;
import gg.moonflower.etched.common.network.play.SetAlbumJukeboxTrackPacket;
import gg.moonflower.etched.common.network.play.SetUrlPacket;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedItems;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class EtchedServerPlayPacketHandler {

    public static void handleSetUrl(SetUrlPacket pkt, ServerPlayer player) {
        if (player.containerMenu instanceof UrlMenu menu) {
            menu.setUrl(pkt.url());
        }
    }

    public static void handleEditMusicLabel(ServerboundEditMusicLabelPacket pkt, ServerPlayer player) {
        int slot = pkt.slot();
        if (!Inventory.isHotbarSlot(slot) && slot != 40) {
            return;
        }

        ItemStack labelStack = player.getInventory().getItem(slot);
        if (!labelStack.is(EtchedItems.MUSIC_LABEL.get())) {
            return;
        }

        labelStack.update(EtchedComponents.MUSIC_LABEL.get(),
                MusicLabelComponent.DEFAULT,
                label -> label.withInfo(StringUtils.normalizeSpace(pkt.artist()), StringUtils.normalizeSpace(pkt.title())));
    }

    public static void handleEditMusicDisc(ServerboundEditMusicDiscPacket pkt, ServerPlayer player) {
        int slot = pkt.slot();
        if (!Inventory.isHotbarSlot(slot) && slot != 40) {
            return;
        }

        ItemStack stack = player.getInventory().getItem(slot);
        if (!stack.is(EtchedItems.ETCHED_MUSIC_DISC.get())) {
            return;
        }

        OwnerComponent owner = stack.get(EtchedComponents.OWNER.get());
        if (owner != null && !owner.owner().equals(player.getUUID())) {
            return;
        }

        String title = StringUtils.normalizeSpace(pkt.title());
        if (title.isEmpty()) {
            return;
        }

        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC.get());
        if (music != null && !music.tracks().isEmpty()) {
            List<TrackData> tracks = new ArrayList<>(music.tracks());
            TrackData first = tracks.get(0);
            tracks.set(0, new TrackData(first.url(), first.artist(), Component.literal(title)));
            stack.set(EtchedComponents.MUSIC.get(), new MusicTrackComponent(tracks));
        }

        TrackData album = stack.get(EtchedComponents.ALBUM.get());
        if (album != null) {
            stack.set(EtchedComponents.ALBUM.get(), new TrackData(album.url(), album.artist(), Component.literal(title)));
        }
    }

    public static void handleApplyDiscDyes(ServerboundApplyDiscDyesPacket pkt, ServerPlayer player) {
        if (player.containerMenu instanceof EditMusicDiscMenu menu && menu.getDiscSlot() == pkt.discSlot()) {
            menu.applyPending();
        }
    }

    public static void handleSetAlbumJukeboxTrack(SetAlbumJukeboxTrackPacket pkt, ServerPlayer player) {
        if (player.containerMenu instanceof AlbumJukeboxMenu menu) {
            ServerLevel level = player.level();
            if (menu.setPlayingTrack(level, pkt)) {
                SetAlbumJukeboxTrackPacket update = new SetAlbumJukeboxTrackPacket(pkt.playingIndex(), pkt.track());
                for (ServerPlayer tracking : PlayerLookup.tracking(level, ChunkPos.containing(menu.getPos()))) {
                    ServerPlayNetworking.send(tracking, update);
                }
            }
        }
    }
}