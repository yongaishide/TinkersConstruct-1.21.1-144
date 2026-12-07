package slimeknights.tconstruct.compat.recipe.helper;

import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import slimeknights.mantle.recipe.helper.ItemOutput;

/** Bridges ItemOutput helpers removed from Mantle 1.21. */
public final class ItemOutputHelper {
  private ItemOutputHelper() {}

  /** {@return the tag of a tag-based output, or null if the output is a direct stack} */
  public static TagKey<Item> getTag(ItemOutput output) {
    return output.getValueOrTag().right().orElse(null);
  }
}