package slimeknights.tconstruct.compat.recipe;

import net.minecraft.world.item.ItemStack;

/** Base inventory for inventories that do not use items. */
public interface IEmptyContainer extends IRecipeContainer {
  /** Empty inventory instance, for cases where a nonnull inventory is required. */
  IEmptyContainer EMPTY = new IEmptyContainer() {};

  @Deprecated
  @Override
  default ItemStack getItem(int index) {
    return ItemStack.EMPTY;
  }

  @Deprecated
  @Override
  default boolean isEmpty() {
    return true;
  }

  @Deprecated
  @Override
  default int getContainerSize() {
    return 0;
  }
}
