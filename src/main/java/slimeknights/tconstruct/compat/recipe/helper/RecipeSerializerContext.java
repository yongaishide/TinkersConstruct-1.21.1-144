package slimeknights.tconstruct.compat.recipe.helper;

import slimeknights.mantle.data.loadable.field.ContextKey;

/** Context keys for TConstruct recipe serializers, replacing the removed Mantle 1.20 keys. */
public final class RecipeSerializerContext {
  /** Key for the type-aware serializer used by casting and molding recipes. */
  public static final ContextKey<TypeAwareRecipeSerializer<?>> TYPED_SERIALIZER = new ContextKey<>("typed_serializer");

  private RecipeSerializerContext() {}
}
