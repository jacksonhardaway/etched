package gg.moonflower.etched.common.item;

import gg.moonflower.etched.api.record.PlayableRecord;
import gg.moonflower.etched.api.sound.SoundTracker;
import gg.moonflower.etched.common.component.PausedComponent;
import gg.moonflower.etched.common.component.PlayingRecordComponent;
import gg.moonflower.etched.common.menu.BoomboxMenu;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.registry.EtchedComponents;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

public class BoomboxItem extends Item implements ContainerItem {

    private static final Map<Integer, ItemStack> PLAYING_RECORDS = new Int2ObjectArrayMap<>();
    private static final Component PAUSE = Component.translatable("item." + Etched.MOD_ID + ".boombox.pause", Component.keybind("key.sneak"), Component.keybind("key.use")).withStyle(ChatFormatting.GRAY);

    public BoomboxItem(Properties properties) {
        super(properties);
    }

    public static void onLivingEntityUpdateClient(LivingEntity entity) {
        ItemStack newPlayingRecord = ItemStack.EMPTY;
        boolean paused = false;

        if (entity instanceof Player player && Minecraft.getInstance().getCameraEntity() == entity) {
            ItemStack carried = player.inventoryMenu.getCarried();
            if (hasRecord(carried)) {
                newPlayingRecord = getRecord(carried);
                paused = carried.has(EtchedComponents.PAUSED.get());
            }
        }

        if (newPlayingRecord.isEmpty()) {
            for (InteractionHand hand : InteractionHand.values()) {
                ItemStack stack = entity.getItemInHand(hand);
                if (hasRecord(stack)) {
                    newPlayingRecord = getRecord(stack);
                    paused = stack.has(EtchedComponents.PAUSED.get());
                    break;
                }
            }
        }

        if (entity instanceof Player player && newPlayingRecord.isEmpty() && Minecraft.getInstance().getCameraEntity() == entity) {
            for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
                if (hasRecord(stack)) {
                    newPlayingRecord = getRecord(stack);
                    paused = stack.has(EtchedComponents.PAUSED.get());
                    break;
                }
            }
        }

        updatePlaying(entity, newPlayingRecord, paused);
    }

    private static void updatePlaying(Entity entity, ItemStack record, boolean paused) {
        int entityId = entity.getId();
        ItemStack current = PLAYING_RECORDS.getOrDefault(entityId, ItemStack.EMPTY);

        if (record.isEmpty()) {
            if (!current.isEmpty()) {
                SoundTracker.setEntityPaused(entityId, false);
                SoundTracker.playBoombox(entityId, ItemStack.EMPTY);
                PLAYING_RECORDS.remove(entityId);
            }
            return;
        }

        if (ItemStack.matches(current, record)) {
            // Same record: pausing/resuming only toggles the stream, the position is kept.
            SoundTracker.setEntityPaused(entityId, paused);
            return;
        }

        SoundTracker.playBoombox(entityId, record);
        PLAYING_RECORDS.put(entityId, record);
        SoundTracker.setEntityPaused(entityId, paused);
    }

    // TODO(fabric): NeoForge's Item#onEntityItemUpdate hook has no Fabric equivalent. Boomboxes dropped
    // on the ground therefore do not start playing until they are picked up again.

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSecondaryUseActive()) {
            if (stack.has(EtchedComponents.PAUSED.get())) {
                stack.remove(EtchedComponents.PAUSED.get());
            } else {
                stack.set(EtchedComponents.PAUSED.get(), PausedComponent.INSTANCE);
            }
            return InteractionResult.SUCCESS;
        }
        if (!Etched.SERVER_CONFIG.useBoomboxMenu.get()) {
            return InteractionResult.FAIL;
        }
        return ContainerItem.super.use(this, level, player, hand);
    }

    @Override
    public AbstractContainerMenu constructMenu(int containerId, Inventory inventory, Player player, int index) {
        return new BoomboxMenu(containerId, inventory, index);
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack boombox, Slot slot, ClickAction clickAction, Player player) {
        if (Etched.SERVER_CONFIG.useBoomboxMenu.get()) {
            return false;
        }
        if (clickAction != ClickAction.SECONDARY) {
            return false;
        }

        ItemStack clickItem = slot.getItem();
        if (clickItem.isEmpty()) {
            ItemStack record = getRecord(boombox);
            if (!record.isEmpty()) {
                player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
                setRecord(boombox, slot.safeInsert(record));
                return true;
            }
        } else if (PlayableRecord.isPlayableRecord(clickItem)) {
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
            ItemStack old = getRecord(boombox);
            setRecord(boombox, slot.safeTake(clickItem.getCount(), 1, player).split(1));
            slot.set(old);
            return true;
        }

        return false;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack boombox, ItemStack clickItem, Slot slot, ClickAction clickAction, Player player, SlotAccess slotAccess) {
        if (Etched.SERVER_CONFIG.useBoomboxMenu.get()) {
            return false;
        }
        if (clickAction != ClickAction.SECONDARY) {
            return false;
        }

        if (slot.allowModification(player)) {
            if (clickItem.isEmpty()) {
                ItemStack record = getRecord(boombox);
                if (!record.isEmpty()) {
                    player.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
                    slotAccess.set(record);
                    setRecord(boombox, ItemStack.EMPTY);
                    return true;
                }
            } else if (PlayableRecord.isPlayableRecord(clickItem)) {
                ItemStack old = getRecord(boombox);
                if (old.isEmpty() || clickItem.getCount() == 1) {
                    player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + player.level().getRandom().nextFloat() * 0.4F);
                    setRecord(boombox, clickItem.split(1));
                    slotAccess.set(old);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    @Deprecated
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        tooltipComponents.accept(PAUSE);
    }

    /**
     * Retrieves the current hand boombox sounds are coming from for the specified entity.
     *
     * @param entity The entity to check
     * @return The hand the entity is using or <code>null</code> if no boombox is playing
     */
    public static @Nullable InteractionHand getPlayingHand(LivingEntity entity) {
        if (!PLAYING_RECORDS.containsKey(entity.getId())) {
            return null;
        }
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = entity.getItemInHand(hand);
            if (hasRecord(stack) && !stack.has(EtchedComponents.PAUSED.get())) {
                return hand;
            }
        }
        return null;
    }

    public static boolean hasRecord(ItemStack stack) {
        return stack.has(EtchedComponents.PLAYING_RECORD.get());
    }

    public static ItemStack getRecord(ItemStack stack) {
        PlayingRecordComponent record = stack.get(EtchedComponents.PLAYING_RECORD.get());
        return record != null ? record.stack() : ItemStack.EMPTY;
    }

    public static void setRecord(ItemStack stack, ItemStack record) {
        if (record.isEmpty()) {
            stack.remove(EtchedComponents.PLAYING_RECORD.get());
        } else {
            stack.set(EtchedComponents.PLAYING_RECORD.get(), new PlayingRecordComponent(record.copyWithCount(1)));
        }
    }
}