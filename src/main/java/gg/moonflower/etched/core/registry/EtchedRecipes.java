package gg.moonflower.etched.core.registry;

import gg.moonflower.etched.common.recipe.MusicDiscCloningRecipe;
import gg.moonflower.etched.common.recipe.MusicLabelDyeRecipe;
import gg.moonflower.etched.common.recipe.MusicLabelMergeRecipe;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;

public class EtchedRecipes {

    public static final RegistryEntry<RecipeSerializer<MusicLabelMergeRecipe>> COMPLEX_MUSIC_LABEL = RegistryEntry.register(BuiltInRegistries.RECIPE_SERIALIZER, "merge_music_label", () -> MusicLabelMergeRecipe.SERIALIZER);
    public static final RegistryEntry<RecipeSerializer<MusicDiscCloningRecipe>> CLONE_MUSIC_DISC = RegistryEntry.register(BuiltInRegistries.RECIPE_SERIALIZER, "music_disc_cloning", () -> MusicDiscCloningRecipe.SERIALIZER);
    public static final RegistryEntry<RecipeSerializer<MusicLabelDyeRecipe>> DYE_MUSIC_LABEL = RegistryEntry.register(BuiltInRegistries.RECIPE_SERIALIZER, "dye_music_label", () -> MusicLabelDyeRecipe.SERIALIZER);

    public static void register() {
    }
}
