package slimeknights.tconstruct.compat.recipe;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

import java.util.Set;

/**
 * {@link Recipe} extension for an inventory wrapper containing a single item.
 * Compatibility copy of Mantle's 1.20-era single stack container.
 */
public interface ISingleStackContainer extends IRecipeContainer {
  /** Gets the relevant item in this inventory. */
  ItemStack getStack();

  /* Multistack methods, redundant now */

  @Deprecated
  @Override
  default ItemStack getItem(int index) {
    return index == 0 ? getStack() : ItemStack.EMPTY;
  }

  @Override
  default boolean isEmpty() {
    return getStack().isEmpty();
  }

  @Deprecated
  @Override
  default int getContainerSize() {
    return 1;
  }

  /* Utils made more efficient */

  @Override
  default int countItem(Item itemIn) {
    ItemStack stack = getStack();
    if (stack.getItem() == itemIn) {
      return stack.getCount();
    }
    return 0;
  }

  @Override
  default boolean hasAnyOf(Set<Item> set) {
    ItemStack stack = getStack();
    return !stack.isEmpty() && set.contains(stack.getItem());
  }
}
