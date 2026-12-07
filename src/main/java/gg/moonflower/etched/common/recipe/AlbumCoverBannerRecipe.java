package gg.moonflower.etched.common.recipe;

import gg.moonflower.etched.core.registry.EtchedItems;
import gg.moonflower.etched.core.registry.EtchedRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BannerPatternLayers;

public class AlbumCoverBannerRecipe extends CustomRecipe {
    public AlbumCoverBannerRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        ItemStack albumCover = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof BannerItem) {
                if (!banner.isEmpty()) {
                    return false;
                }
                banner = stack;
            } else if (stack.is(EtchedItems.ALBUM_COVER.get())) {
                if (!albumCover.isEmpty()) {
                    return false;
                }
                albumCover = stack;
            } else {
                return false;
            }
        }

        return !albumCover.isEmpty() && !banner.isEmpty();
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack albumCover = ItemStack.EMPTY;
        ItemStack banner = ItemStack.EMPTY;

        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.getItem() instanceof BannerItem) {
                banner = stack;
            } else if (stack.is(EtchedItems.ALBUM_COVER.get())) {
                albumCover = stack.copyWithCount(1);
            }
        }

        if (albumCover.isEmpty() || banner.isEmpty()) {
            return ItemStack.EMPTY;
        }

        BannerPatternLayers patterns = banner.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        albumCover.set(DataComponents.BANNER_PATTERNS, patterns);
        albumCover.set(DataComponents.BASE_COLOR, ((BannerItem) banner.getItem()).getColor());
        return albumCover;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 2;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return EtchedRecipes.ALBUM_COVER_BANNER.get();
    }
}
