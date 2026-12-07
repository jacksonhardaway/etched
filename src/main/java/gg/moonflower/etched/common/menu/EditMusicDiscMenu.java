package gg.moonflower.etched.common.menu;

import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedItems;
import gg.moonflower.etched.core.registry.EtchedMenus;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

/**
 * Container used by the disc editor: three dye slots (disc, label 1, label 2) plus the player inventory.
 *
 * <p>Dyes are only consumed when the player confirms with "Done"; the colours are applied to the held
 * disc at that point. Closing the screen without confirming returns the dyes to the player.</p>
 */
public class EditMusicDiscMenu extends AbstractContainerMenu {

    public static final int DYE_SLOT_Y = 58;
    public static final int DYE_SLOT_SPACING = 44;
    public static final int DYE_SLOT_X = 20;
    public static final int ARROW_X = 128;
    public static final int ARROW_Y = 59;
    public static final int PREVIEW_SLOT_X = 156;
    public static final int PREVIEW_SLOT_Y = 58;
    public static final int INV_X = 12;
    public static final int INV_Y = 108;
    public static final int HOTBAR_Y = 166;

    private static final Identifier DYE_SLOT_HINT = Identifier.withDefaultNamespace("container/slot/dye");

    private final Player player;
    private final int discSlot;
    private final SimpleContainer dyes = new SimpleContainer(3);
    private final SimpleContainer preview = new SimpleContainer(1);

    public EditMusicDiscMenu(int containerId, Inventory inventory, int discSlot) {
        super(EtchedMenus.EDIT_MUSIC_DISC_MENU.get(), containerId);
        this.player = inventory.player;
        this.discSlot = discSlot;

        for (int i = 0; i < 3; i++) {
            this.addSlot(new Slot(this.dyes, i, DYE_SLOT_X + i * DYE_SLOT_SPACING, DYE_SLOT_Y) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return stack.has(DataComponents.DYE);
                }

                @Override
                public int getMaxStackSize() {
                    return 1;
                }

                @Override
                public Identifier getNoItemIcon() {
                    return DYE_SLOT_HINT;
                }

                @Override
                public void set(ItemStack stack) {
                    super.set(stack);
                    EditMusicDiscMenu.this.updatePreview();
                }
            });
        }

        // Result preview: shows the disc with the selected dyes, cannot be taken out.
        this.addSlot(new Slot(this.preview, 0, PREVIEW_SLOT_X, PREVIEW_SLOT_Y) {
            @Override
            public boolean mayPickup(Player player) {
                return false;
            }

            @Override
            public boolean mayPlace(ItemStack stack) {
                return false;
            }
        });

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inventory, col + row * 9 + 9, INV_X + col * 18, INV_Y + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inventory, col, INV_X + col * 18, HOTBAR_Y));
        }

        this.updatePreview();
    }

    /**
     * Recomputes the preview slot: a copy of the held disc with the currently selected dyes applied.
     */
    public void updatePreview() {
        if (this.player.level().isClientSide()) {
            return;
        }

        ItemStack disc = this.getDisc();
        if (disc.isEmpty() || !disc.is(EtchedItems.ETCHED_MUSIC_DISC.get())) {
            this.preview.setItem(0, ItemStack.EMPTY);
            return;
        }

        ItemStack result = disc.copy();
        for (int i = 0; i < 3; i++) {
            ItemStack dye = this.dyes.getItem(i);
            if (dye.isEmpty()) {
                continue;
            }
            DyeColor color = dye.get(DataComponents.DYE);
            if (color != null) {
                applyColor(result, i, color.getTextureDiffuseColor() & 0xFFFFFF);
            }
        }
        this.preview.setItem(0, result);
    }

    public int getDiscSlot() {
        return this.discSlot;
    }

    public ItemStack getDisc() {
        return this.player.getInventory().getItem(this.discSlot);
    }

    /**
     * Applies the dyes currently placed in the slots to the disc and consumes one dye per used slot.
     *
     * @return whether anything was changed
     */
    public boolean applyPending() {
        if (this.player.level().isClientSide()) {
            return false;
        }

        ItemStack disc = this.getDisc();
        if (disc.isEmpty() || !disc.is(EtchedItems.ETCHED_MUSIC_DISC.get())) {
            return false;
        }

        boolean changed = false;
        for (int i = 0; i < 3; i++) {
            ItemStack dye = this.dyes.getItem(i);
            if (dye.isEmpty()) {
                continue;
            }
            DyeColor color = dye.get(DataComponents.DYE);
            if (color == null) {
                continue;
            }
            applyColor(disc, i, color.getTextureDiffuseColor() & 0xFFFFFF);
            dye.shrink(1);
            if (dye.isEmpty()) {
                this.dyes.setItem(i, ItemStack.EMPTY);
            }
            changed = true;
        }

        if (changed) {
            this.updatePreview();
            this.broadcastChanges();
        }
        return changed;
    }

    /**
     * Writes a colour into the disc stack. Index 0 = disc, 1 = primary label, 2 = secondary label.
     */
    public static void applyColor(ItemStack disc, int index, int rgb) {
        DiscAppearanceComponent appearance = disc.getOrDefault(EtchedComponents.DISC_APPEARANCE.get(), DiscAppearanceComponent.DEFAULT);
        switch (index) {
            case 0 -> disc.set(DataComponents.DYED_COLOR, new DyedItemColor(rgb));
            case 1 -> disc.set(EtchedComponents.DISC_APPEARANCE.get(), new DiscAppearanceComponent(appearance.pattern(), appearance.discColor(), rgb, appearance.labelSecondaryColor()));
            default -> disc.set(EtchedComponents.DISC_APPEARANCE.get(), new DiscAppearanceComponent(appearance.pattern(), appearance.discColor(), appearance.labelPrimaryColor(), rgb));
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (index < 0 || index >= this.slots.size()) {
            return ItemStack.EMPTY;
        }

        Slot source = this.slots.get(index);
        if (!source.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = source.getItem();
        if (stack.has(DataComponents.DYE)) {
            for (int i = 0; i < 3; i++) {
                Slot dyeSlot = this.slots.get(i);
                if (!dyeSlot.hasItem() && dyeSlot.mayPlace(stack)) {
                    dyeSlot.set(stack.copyWithCount(1));
                    stack.shrink(1);
                    source.setChanged();
                    return stack.isEmpty() ? ItemStack.EMPTY : stack;
                }
            }
        }

        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        // Unused dyes go back to the player instead of being voided.
        this.clearContainer(player, this.dyes);
    }
}
