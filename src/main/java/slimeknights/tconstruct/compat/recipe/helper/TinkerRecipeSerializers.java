package slimeknights.tconstruct.compat.recipe.helper;

import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.mantle.data.loadable.record.RecordLoadable;

import java.util.function.Supplier;

/** Helpers for recipe serializers whose recipe type differs from the serializer registration. */
public final class TinkerRecipeSerializers {
  @SuppressWarnings({"unchecked", "rawtypes"})
  public static <T extends Recipe<?>> TypeAwareRecipeSerializer<T> of(RecordLoadable<T> loadable, Supplier<? extends RecipeType<?>> type) {
    return TinkerLoadableSerializer.of(loadable, (Supplier) type);
  }

  private TinkerRecipeSerializers() {}
}
