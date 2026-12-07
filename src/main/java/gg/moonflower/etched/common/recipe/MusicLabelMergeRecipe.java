package gg.moonflower.etched.common.recipe;

import com.mojang.serialization.MapCodec;
import gg.moonflower.etched.common.component.MusicLabelComponent;
import gg.moonflower.etched.core.registry.EtchedComponents;
import gg.moonflower.etched.core.registry.EtchedRecipes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class MusicLabelMergeRecipe extends CustomRecipe {

    public static final MapCodec<MusicLabelMergeRecipe> MAP_CODEC = MapCodec.unit(MusicLabelMergeRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, MusicLabelMergeRecipe> STREAM_CODEC = StreamCodec.unit(new MusicLabelMergeRecipe());
    public static final RecipeSerializer<MusicLabelMergeRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public MusicLabelMergeRecipe() {
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        int count = 0;

        for (int i = 0; i < input.size(); ++i) {
            ItemStack stack = input.getItem(i);
            if (!stack.isEmpty()) {
                if (!stack.has(EtchedComponents.MUSIC_LABEL.get())) {
                    return false;
                }
                count++;
            }
        }

        return count == 2;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        List<ItemStack> labels = new ArrayList<>(2);
        for (int j = 0; j < input.size(); ++j) {
            ItemStack stack = input.getItem(j);
            if (!stack.isEmpty()) {
                if (stack.has(EtchedComponents.MUSIC_LABEL.get())) {
                    labels.add(stack.copyWithCount(1));
                }
                if (labels.size() > 2) {
                    return ItemStack.EMPTY;
                }
            }
        }

        if (labels.size() != 2) {
            return ItemStack.EMPTY;
        }

        ItemStack first = labels.get(0);
        ItemStack second = labels.get(1);
        MusicLabelComponent firstLabel = first.getOrDefault(EtchedComponents.MUSIC_LABEL.get(), MusicLabelComponent.DEFAULT);
        MusicLabelComponent secondLabel = second.getOrDefault(EtchedComponents.MUSIC_LABEL.get(), MusicLabelComponent.DEFAULT);

        if (!firstLabel.simple() || !secondLabel.simple()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = first.copy();
        stack.set(EtchedComponents.MUSIC_LABEL.get(), merge(firstLabel, secondLabel));
        return stack;
    }

    private static MusicLabelComponent merge(MusicLabelComponent first, MusicLabelComponent second) {
        boolean hasFirst = !first.equals(MusicLabelComponent.DEFAULT);
        boolean hasSecond = !second.equals(MusicLabelComponent.DEFAULT);
        if (hasFirst ^ hasSecond) {
            return hasFirst ? first : second;
        }
        if (!hasFirst) {
            return MusicLabelComponent.DEFAULT;
        }

        String author = first.artist().isBlank() ? second.artist() : first.artist();
        String title = first.title().isBlank() ? second.title() : first.title();
        if (title.isBlank()) {
            title = MusicLabelComponent.DEFAULT.title();
        }

        return new MusicLabelComponent(author, title, first.primaryColor(), second.primaryColor());
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}