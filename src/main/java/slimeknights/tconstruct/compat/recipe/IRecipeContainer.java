package slimeknights.tconstruct.compat.recipe;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;

/**
 * {@link Container} extension for a recipe that only needs read access.
 * Compatibility copy of Mantle's 1.20-era recipe container.
 */
public interface IRecipeContainer extends Container, RecipeInput {
  @Override
  default int size() {
    return getContainerSize();
  }

  @Override
  default boolean isEmpty() {
    return RecipeInput.super.isEmpty();
  }

  /* Unsupported operations */

  @Deprecated
  @Override
  default ItemStack removeItem(int index, int count) {
    throw new UnsupportedOperationException();
  }

  @Deprecated
  @Override
  default ItemStack removeItemNoUpdate(int index) {
    throw new UnsupportedOperationException();
  }

  @Deprecated
  @Override
  default void setItem(int index, ItemStack stack) {
    throw new UnsupportedOperationException();
  }

  @Deprecated
  @Override
  default void clearContent() {
    throw new UnsupportedOperationException();
  }

  /* Unused */

  @Deprecated
  @Override
  default void setChanged() {}

  @Deprecated
  @Override
  default boolean stillValid(Player player) {
    return true;
  }
}
