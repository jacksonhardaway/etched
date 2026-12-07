package gg.moonflower.etched.common.item;

import gg.moonflower.etched.common.component.OwnerComponent;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import gg.moonflower.etched.common.menu.EditMusicDiscMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Etched music disc. Right clicking opens the editor that lets the player rename the track and
 * recolour both the disc itself and its label.
 */
public class EtchedMusicDiscItem extends Item {

    public EtchedMusicDiscItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        OwnerComponent owner = stack.get(EtchedComponents.OWNER.get());
        if (owner != null && !owner.owner().equals(player.getUUID())) {
            if (level.isClientSide()) {
                player.sendOverlayMessage(Component.translatable("item.etched.etched_music_disc.not_owner"));
            }
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide()) {
            int slot = hand == InteractionHand.MAIN_HAND ? player.getInventory().getSelectedSlot() : 40;
            player.openMenu(new DiscMenuProvider(slot));
        }
        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResult.SUCCESS;
    }

    private record DiscMenuProvider(int slot) implements ExtendedMenuProvider<Integer> {
        @Override
        public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
            return new EditMusicDiscMenu(containerId, inventory, this.slot);
        }

        @Override
        public Integer getScreenOpeningData(ServerPlayer player) {
            return this.slot;
        }

        @Override
        public Component getDisplayName() {
            return Component.translatable("screen.etched.edit_music_disc.title");
        }
    }
}
