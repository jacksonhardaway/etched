package gg.moonflower.etched.client.color;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import gg.moonflower.etched.common.component.DiscAppearanceComponent;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.core.registry.EtchedComponents;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/**
 * Custom item tint source used by the etched disc and music label models.
 *
 * <p>26.1 models get their colours from data ({@code "tints"} in the item definition), and the
 * built-in {@code minecraft:dye} tint only reads {@code dyed_color}, so Etched exposes its own tint
 * type reading {@code disc_appearance} / {@code music_label}.</p>
 */
public record EtchedItemTint(Kind kind) implements ItemTintSource {

    public static final MapCodec<EtchedItemTint> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Kind.CODEC.fieldOf("kind").forGetter(EtchedItemTint::kind)
    ).apply(instance, EtchedItemTint::new));

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity) {
        DiscAppearanceComponent disc = stack.get(EtchedComponents.DISC_APPEARANCE.get());
        MusicLabelComponent label = stack.get(EtchedComponents.MUSIC_LABEL.get());
        return switch (this.kind) {
            case DISC_COLOR -> {
                int base = disc == null ? DiscAppearanceComponent.DEFAULT.discColor() : disc.discColor();
                yield 0xFF000000 | DyedItemColor.getOrDefault(stack, base & 0xFFFFFF);
            }
            case LABEL_PRIMARY -> disc == null ? DiscAppearanceComponent.DEFAULT.labelPrimaryColor() : disc.labelPrimaryColor();
            case LABEL_SECONDARY -> disc == null ? DiscAppearanceComponent.DEFAULT.labelSecondaryColor() : disc.labelSecondaryColor();
            case MUSIC_LABEL_PRIMARY -> label == null ? MusicLabelComponent.DEFAULT.primaryColor() : label.primaryColor();
            case MUSIC_LABEL_SECONDARY -> label == null ? MusicLabelComponent.DEFAULT.secondaryColor() : label.secondaryColor();
            case BLANK_DISC -> 0xFF000000 | DyedItemColor.getOrDefault(stack, 0x515151);
        };
    }

    @Override
    public MapCodec<? extends ItemTintSource> type() {
        return CODEC;
    }

    public enum Kind implements StringRepresentable {
        DISC_COLOR,
        LABEL_PRIMARY,
        LABEL_SECONDARY,
        MUSIC_LABEL_PRIMARY,
        MUSIC_LABEL_SECONDARY,
        BLANK_DISC;

        public static final Codec<Kind> CODEC = StringRepresentable.fromEnum(Kind::values);

        @Override
        public String getSerializedName() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }
    }
}
