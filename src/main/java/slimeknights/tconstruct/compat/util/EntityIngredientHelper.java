package slimeknights.tconstruct.compat.util;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import slimeknights.mantle.recipe.ingredient.EntityIngredient;

import java.util.List;
import java.util.Objects;

/** Bridge for the 1.20 {@code EntityIngredient#getEggs()} helper removed in Mantle 1.21. */
public final class EntityIngredientHelper {
  private EntityIngredientHelper() {}

  public static List<ItemStack> getEggs(EntityIngredient ingredient) {
    return ingredient.getTypes().stream().map(type -> {
      SpawnEggItem egg = SpawnEggItem.byId(type);
      if (egg == null) {
        egg = DeferredSpawnEggItem.deferredOnlyById(type);
      }
      return new ItemStack(Objects.requireNonNullElse(egg, Items.AIR));
    }).toList();
  }
}