package gg.moonflower.etched.core.compat.jei;

import gg.moonflower.etched.common.recipe.AlbumCoverBannerRecipe;
import gg.moonflower.etched.core.Etched;
import gg.moonflower.etched.core.registry.EtchedItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@JeiPlugin
public class EtchedJeiPlugin implements IModPlugin {
    private static final ResourceLocation PLUGIN_UID = Etched.etchedPath("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return PLUGIN_UID;
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        boolean hasBannerRecipe = level.getRecipeManager()
                .getAllRecipesFor(RecipeType.CRAFTING)
                .stream()
                .anyMatch(holder -> holder.value() instanceof AlbumCoverBannerRecipe);
        if (!hasBannerRecipe) {
            return;
        }

        List<RecipeHolder<CraftingRecipe>> recipes = createBannerRecipes();
        if (!recipes.isEmpty()) {
            registration.addRecipes(RecipeTypes.CRAFTING, recipes);
        }
    }

    private static List<RecipeHolder<CraftingRecipe>> createBannerRecipes() {
        Set<DyeColor> seenColors = EnumSet.noneOf(DyeColor.class);
        List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();

        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ItemTags.BANNERS)) {
            if (!(holder.value() instanceof BannerItem banner)) {
                continue;
            }
            DyeColor color = banner.getColor();
            if (!seenColors.add(color)) {
                continue;
            }

            ItemStack output = new ItemStack(EtchedItems.ALBUM_COVER.get());
            output.set(DataComponents.BASE_COLOR, color);

            NonNullList<Ingredient> inputs = NonNullList.of(
                    Ingredient.EMPTY,
                    Ingredient.of(EtchedItems.ALBUM_COVER.get()),
                    Ingredient.of(banner)
            );

            ResourceLocation id = Etched.etchedPath("jei.album_cover_banner." + color.getName());
            CraftingRecipe recipe = new ShapelessRecipe(
                    "jei.etched.album_cover_banner",
                    CraftingBookCategory.MISC,
                    output,
                    inputs
            );
            recipes.add(new RecipeHolder<>(id, recipe));
        }

        return recipes;
    }
}
