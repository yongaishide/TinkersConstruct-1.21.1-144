package slimeknights.tconstruct.compat.util;

import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.util.RetexturedHelper;

/** Bridges RetexturedHelper helpers removed from Mantle 1.21. */
public final class RetexturedHelperCompat {
  private RetexturedHelperCompat() {}

  /** {@return the texture name for the given stack, or an empty string} */
  public static String getTextureName(ItemStack stack) {
    return Loadables.BLOCK.getString(RetexturedHelper.getTexture(stack));
  }
}