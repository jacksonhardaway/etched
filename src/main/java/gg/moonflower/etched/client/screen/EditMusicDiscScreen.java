package gg.moonflower.etched.client.screen;

import gg.moonflower.etched.api.record.TrackData;
import gg.moonflower.etched.common.component.MusicTrackComponent;
import gg.moonflower.etched.common.menu.EditMusicDiscMenu;
import gg.moonflower.etched.common.network.play.ServerboundApplyDiscDyesPacket;
import gg.moonflower.etched.common.network.play.ServerboundEditMusicDiscPacket;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedItems;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * Disc editor: rename the track, drop dyes into the three dye slots and confirm to apply them.
 *
 * <p>The result slot shows a live preview of the disc with the selected dyes applied.</p>
 */
public class EditMusicDiscScreen extends AbstractContainerScreen<EditMusicDiscMenu> {

    private static final Component NAME_COMPONENT = Component.translatable("screen.etched.edit_music_disc.name");
    private static final Component[] PART_LABELS = {
            Component.translatable("screen.etched.edit_music_disc.part_disc"),
            Component.translatable("screen.etched.edit_music_disc.part_label_1"),
            Component.translatable("screen.etched.edit_music_disc.part_label_2")
    };

    private static final Identifier SLOT_TEXTURE = Etched.etchedPath("textures/gui/slot.png");
    /** The vanilla crafting-table arrow, used between the dye slots and the result slot. */
    private static final Identifier ARROW_TEXTURE = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");

    private static final int LABEL_COLOR = 0xFF404040;

    private final String currentTitle;
    private EditBox nameBox;

    public EditMusicDiscScreen(EditMusicDiscMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, 186, 190);
        this.currentTitle = getTitle(menu);
    }

    private static String getTitle(EditMusicDiscMenu menu) {
        ItemStack stack = menu.getDisc();
        MusicTrackComponent music = stack.get(EtchedComponents.MUSIC.get());
        if (music != null) {
            List<TrackData> tracks = music.tracks();
            if (!tracks.isEmpty() && tracks.get(0).title() != null) {
                return tracks.get(0).title().getString();
            }
        }
        return stack.getHoverName().getString();
    }

    @Override
    protected void init() {
        super.init();

        this.nameBox = new EditBox(this.font, this.leftPos + 10, this.topPos + 26, this.imageWidth - 20, 16, NAME_COMPONENT);
        this.nameBox.setValue(this.currentTitle);
        this.nameBox.setTextColor(-1);
        this.nameBox.setTextColorUneditable(-1);
        this.nameBox.setMaxLength(128);
        this.nameBox.setBordered(true);
        this.nameBox.setCanLoseFocus(true);
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.saveChanges();
            this.minecraft.setScreen(null);
        }).bounds(this.leftPos, this.topPos + this.imageHeight + 4, this.imageWidth, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(graphics);

        int left = this.leftPos;
        int top = this.topPos;

        graphics.fill(left, top, left + this.imageWidth, top + this.imageHeight, 0xFFC6C6C6);
        graphics.fill(left, top, left + this.imageWidth, top + 1, 0xFF000000);
        graphics.fill(left, top + this.imageHeight - 1, left + this.imageWidth, top + this.imageHeight, 0xFF000000);
        graphics.fill(left, top, left + 1, top + this.imageHeight, 0xFF000000);
        graphics.fill(left + this.imageWidth - 1, top, left + this.imageWidth, top + this.imageHeight, 0xFF000000);

        // Slot backgrounds (the vanilla container texture is not drawn because this screen uses a plain panel).
        for (net.minecraft.world.inventory.Slot slot : this.menu.slots) {
            graphics.blit(RenderPipelines.GUI_TEXTURED, SLOT_TEXTURE, left + slot.x - 1, top + slot.y - 1, 0, 0, 18, 18, 18, 18);
        }

        graphics.text(this.font, NAME_COMPONENT, left + 10, top + 16, LABEL_COLOR, false);

        for (int i = 0; i < PART_LABELS.length; i++) {
            int slotX = EditMusicDiscMenu.DYE_SLOT_X + i * EditMusicDiscMenu.DYE_SLOT_SPACING;
            int width = this.font.width(PART_LABELS[i]);
            graphics.text(this.font, PART_LABELS[i], left + slotX + 8 - width / 2, top + EditMusicDiscMenu.DYE_SLOT_Y - 11, LABEL_COLOR, false);
        }

        // Crafting-table arrow pointing at the result slot.
        graphics.blit(RenderPipelines.GUI_TEXTURED, ARROW_TEXTURE, left + EditMusicDiscMenu.ARROW_X, top + EditMusicDiscMenu.ARROW_Y, 90, 35, 22, 15, 256, 256);
    }


    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void saveChanges() {
        ItemStack disc = this.menu.getDisc();
        if (disc.isEmpty() || !disc.is(EtchedItems.ETCHED_MUSIC_DISC.get())) {
            return;
        }

        String title = this.nameBox == null ? this.currentTitle : this.nameBox.getValue().trim();
        if (title.isEmpty()) {
            title = this.currentTitle;
        }

        ClientPlayNetworking.send(new ServerboundEditMusicDiscPacket(this.menu.getDiscSlot(), title, 0, 0, 0));
        ClientPlayNetworking.send(new ServerboundApplyDiscDyesPacket(this.menu.getDiscSlot()));
    }
}
