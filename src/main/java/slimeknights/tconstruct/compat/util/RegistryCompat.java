package slimeknights.tconstruct.compat.util;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import slimeknights.mantle.registration.object.ItemObject;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** Helpers bridging Mantle object wrappers to vanilla holders. */
public final class RegistryCompat {
  private RegistryCompat() {}

  /** {@return the holder behind an item object, cast to the requested block type} */
  @SuppressWarnings("unchecked")
  public static <T> Holder<T> holder(ItemObject<?, ?> object) {
    return (Holder<T>) object.getHolder();
  }

  /**
   * Creates a holder that resolves its value lazily. Needed for static registration
   * code that runs before {@code RegisterEvent} binds the deferred holders.
   */
  public static <T> Holder<T> lazy(Registry<T> registry, Supplier<? extends T> supplier) {
    return new Holder<>() {
      private Holder<T> delegate() {
        return registry.wrapAsHolder(supplier.get());
      }

      @Override
      public T value() {
        return delegate().value();
      }

      @Override
      public boolean isBound() {
        return true;
      }

      @Override
      public boolean is(ResourceLocation id) {
        return delegate().is(id);
      }

      @Override
      public boolean is(ResourceKey<T> key) {
        return delegate().is(key);
      }

      @Override
      public boolean is(Predicate<ResourceKey<T>> predicate) {
        return delegate().is(predicate);
      }

      @Override
      public boolean is(TagKey<T> tag) {
        return delegate().is(tag);
      }

      @Override
      public boolean is(Holder<T> holder) {
        return delegate().is(holder);
      }

      @Override
      public Stream<TagKey<T>> tags() {
        return delegate().tags();
      }

      @Override
      public Either<ResourceKey<T>, T> unwrap() {
        return delegate().unwrap();
      }

      @Override
      public Optional<ResourceKey<T>> unwrapKey() {
        return delegate().unwrapKey();
      }

      @Override
      public Holder.Kind kind() {
        return delegate().kind();
      }

      @Override
      public boolean canSerializeIn(net.minecraft.core.HolderOwner<T> owner) {
        return delegate().canSerializeIn(owner);
      }
    };
  }
}
