package slimeknights.tconstruct.compat.recipe.helper;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.compat.recipe.IMultiRecipe;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Helpers used in creation of recipes
 */
@SuppressWarnings({"WeakerAccess", "unused"})
public class RecipeHelper {
  private RecipeHelper() {}

  /* Recipe manager utils */

  /** Gets a recipe of a specific class type by name from the manager */
  public static <C extends Recipe<?>> Optional<C> getRecipe(RecipeManager manager, ResourceLocation name, Class<C> clazz) {
    return manager.byKey(name).map(RecipeHolder::value).filter(clazz::isInstance).map(clazz::cast);
  }

  /** Gets a list of all recipes from the manager, safely casting to the specified type. Multi Recipes are kept as a single recipe instance */
  public static <I extends RecipeInput, T extends Recipe<I>, C extends T> List<C> getRecipes(RecipeManager manager, RecipeType<T> type, Class<C> clazz) {
    return manager.getAllRecipesFor(type).stream().map(RecipeHolder::value)
                  .filter(clazz::isInstance)
                  .map(clazz::cast)
                  .collect(Collectors.toList());
  }

  /** Gets a list of recipes for display in a UI list, such as UI buttons. Will be sorted to keep the order the same on both sides, and filtered based on the given predicate and class */
  public static <I extends RecipeInput, T extends Recipe<I>, C extends T> List<C> getUIRecipes(RecipeManager manager, RecipeType<T> type, Class<C> clazz, Predicate<? super C> filter) {
    return manager.getAllRecipesFor(type).stream()
                  .sorted(Comparator.comparing(RecipeHolder::id))
                  .map(RecipeHolder::value)
                  .filter(clazz::isInstance)
                  .map(clazz::cast)
                  .filter(filter)
                  .collect(Collectors.toList());
  }

  /** Gets a list of all recipes from the manager, expanding multi recipes. Intended for use in recipe display such as JEI */
  public static <C> List<C> getJEIRecipes(RegistryAccess access, Stream<? extends Recipe<?>> recipes, Class<C> clazz) {
    return recipes
        .sorted((r1, r2) -> {
          // if one is multi, and the other not, the multi recipe is larger
          boolean m1 = r1 instanceof IMultiRecipe<?>;
          boolean m2 = r2 instanceof IMultiRecipe<?>;
          if (m1 && !m2) return 1;
          if (!m1 && m2) return -1;
          // Codec-backed recipes no longer own their IDs in 1.21; class name is stable for display.
          return r1.getClass().getName().compareTo(r2.getClass().getName());
        })
        .flatMap((recipe) -> {
          // if its a multi recipe, extract child recipes and stream those
          if (recipe instanceof IMultiRecipe<?> multi) {
            // most multiregistries iterate some external registry to list their contents
            // sometimes people do dumb things and register broken objects, so best to avoid breaking the rest of the JEI plugin
            try {
              return multi.getRecipes(access).stream();
            } catch (Exception e) {
              TConstruct.LOG.error("Failed to fetch JEI recipes for multi recipe {}", recipe, e);
              return Stream.empty();
            }
          }
          return Stream.of(recipe);
        })
        .filter(clazz::isInstance)
        .map(clazz::cast)
        .collect(Collectors.toList());
  }

  /** Gets a list of all recipes from the manager, expanding multi recipes. Intended for use in recipe display such as JEI */
  public static <I extends RecipeInput, T extends Recipe<I>, C> List<C> getJEIRecipes(RegistryAccess access, RecipeManager manager, RecipeType<T> type, Class<C> clazz) {
    return getJEIRecipes(access, manager.getAllRecipesFor(type).stream().map(RecipeHolder::value), clazz);
  }
}
