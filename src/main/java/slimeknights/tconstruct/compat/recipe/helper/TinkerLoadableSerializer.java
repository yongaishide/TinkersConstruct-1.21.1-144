package slimeknights.tconstruct.compat.recipe.helper;

import com.mojang.serialization.MapCodec;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import slimeknights.mantle.data.codec.LoadableMapCodec;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.network.codec.StreamableCodec;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.mantle.util.typed.TypedMapBuilder;
import slimeknights.tconstruct.TConstruct;

/**
 * Loadable recipe serializer that restores the 1.20 recipe id context.
 *
 * <p>1.21 recipes are keyed by {@code RecipeHolder}, so the codec gets no id. Tinkers' Construct
 * recipe loadables still read {@link ContextKey#ID}, so we supply a placeholder like the author's
 * Mantle fork did instead of failing the whole parse.
 */
public class TinkerLoadableSerializer<T extends Recipe<?>> implements RecipeSerializer<T> {
  /** Placeholder id used while parsing recipes, matching the author's Mantle fork. */
  public static final ResourceLocation UNBOUND_ID = ResourceLocation.fromNamespaceAndPath(TConstruct.MOD_ID, "unbound_recipe");

  private final RecordLoadable<T> loadable;
  private final MapCodec<T> codec;
  private final StreamCodec<RegistryFriendlyByteBuf,T> streamCodec;

  protected TinkerLoadableSerializer(RecordLoadable<T> loadable) {
    this.loadable = loadable;
    Consumer<TypedMapBuilder> context = builder -> {
      builder.put(ContextKey.ID, UNBOUND_ID);
      builder.put(LoadableRecipeSerializer.SERIALIZER, this);
      builder.put(ContextKey.DEBUG, "Tinkers' Construct recipe");
      addContext(builder);
    };
    this.codec = new LoadableMapCodec<>(loadable, context);
    this.streamCodec = new StreamableCodec<>(loadable, context);
  }

  /** Adds extra context entries, used by the type aware variant. */
  protected void addContext(TypedMapBuilder builder) {}

  public static <T extends Recipe<?>> RecipeSerializer<T> of(RecordLoadable<T> loadable) {
    return new TinkerLoadableSerializer<>(loadable);
  }

  public static <T extends R, R extends Recipe<?>> TypeAwareRecipeSerializer<T> of(RecordLoadable<T> loadable, Supplier<? extends RecipeType<R>> type) {
    return new TypeAware<>(loadable, type);
  }

  @Override
  public MapCodec<T> codec() {
    return codec;
  }

  @Override
  public StreamCodec<RegistryFriendlyByteBuf,T> streamCodec() {
    return streamCodec;
  }

  /** Serializer that also exposes its recipe type. */
  protected static class TypeAware<T extends Recipe<?>> extends TinkerLoadableSerializer<T> implements TypeAwareRecipeSerializer<T> {
    private final Supplier<? extends RecipeType<?>> type;

    protected TypeAware(RecordLoadable<T> loadable, Supplier<? extends RecipeType<?>> type) {
      super(loadable);
      this.type = type;
    }

    @Override
    protected void addContext(TypedMapBuilder builder) {
      builder.put(LoadableRecipeSerializer.TYPE, type.get());
      builder.put(RecipeSerializerContext.TYPED_SERIALIZER, this);
    }

    @Override
    public RecipeType<?> getType() {
      return type.get();
    }
  }
}
