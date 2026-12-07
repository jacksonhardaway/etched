package gg.moonflower.etched.common.recipe;

import com.mojang.serialization.MapCodec;
import gg.moonflower.etched.core.registry.EtchedItems;
import gg.moonflower.etched.core.registry.EtchedRecipes;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalItemTags;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class MusicDiscCloningRecipe extends CustomRecipe {

    public static final MapCodec<MusicDiscCloningRecipe> MAP_CODEC = MapCodec.unit(MusicDiscCloningRecipe::new);
    public static final StreamCodec<RegistryFriendlyByteBuf, MusicDiscCloningRecipe> STREAM_CODEC = StreamCodec.unit(new MusicDiscCloningRecipe());
    public static final RecipeSerializer<MusicDiscCloningRecipe> SERIALIZER = new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

    public MusicDiscCloningRecipe() {
    }

    @Override
    public boolean matches(CraftingInput inv, Level level) {
        ItemStack base = ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;

        for (int j = 0; j < inv.size(); ++j) {
            ItemStack stack = inv.getItem(j);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(ConventionalItemTags.MUSIC_DISCS)) {
                if (!base.isEmpty()) {
                    return false;
                }

                base = stack;
            } else {
                if (!copy.isEmpty()) {
                    return false;
                }
                if (!stack.is(EtchedItems.BLANK_MUSIC_DISC.get())) {
                    return false;
                }

                copy = stack;
            }
        }

        return !base.isEmpty() && !copy.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput container) {
        ItemStack base = ItemStack.EMPTY;
        ItemStack copy = ItemStack.EMPTY;

        for (int j = 0; j < container.size(); ++j) {
            ItemStack stack = container.getItem(j);
            if (stack.isEmpty()) {
                continue;
            }

            if (stack.is(ConventionalItemTags.MUSIC_DISCS)) {
                if (!base.isEmpty()) {
                    return ItemStack.EMPTY;
                }

                base = stack;
            } else {
                if (!copy.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                if (!stack.is(EtchedItems.BLANK_MUSIC_DISC.get())) {
                    return ItemStack.EMPTY;
                }

                copy = stack;
            }
        }

        if (base.isEmpty() || copy.isEmpty()) {
            return ItemStack.EMPTY;
        }

        return base.copyWithCount(1);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput inv) {
        NonNullList<ItemStack> list = NonNullList.withSize(inv.size(), ItemStack.EMPTY);

        for (int i = 0; i < list.size(); ++i) {
            ItemStack stack = inv.getItem(i);
            ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
            if (remainder != null) {
                list.set(i, remainder.create());
            } else if (!stack.is(EtchedItems.BLANK_MUSIC_DISC.get())) {
                list.set(i, stack.copyWithCount(1));
            }
        }

        return list;
    }

    @Override
    public RecipeSerializer<? extends CustomRecipe> getSerializer() {
        return SERIALIZER;
    }
}
