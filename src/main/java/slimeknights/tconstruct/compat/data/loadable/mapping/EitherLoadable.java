package slimeknights.tconstruct.compat.data.loadable.mapping;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.RegistryFriendlyByteBuf;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.compat.data.loadable.IAmLoadable;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Record loadable that chooses a loadable based on the presence of a key.
 * <p>
 * This is a reduced version of Mantle 1.20's {@code EitherLoadable}, covering the record builder used by
 * Tinkers' Construct. The network side always uses the loadable passed to {@link RecordBuilder#build(Loadable)}.
 */
public final class EitherLoadable {
  private EitherLoadable() {}

  /** Creates a new builder for a record */
  public static <T extends IAmLoadable.Record> RecordBuilder<T> record() {
    return new RecordBuilder<>();
  }

  /** Builder class */
  public static final class RecordBuilder<T extends IAmLoadable.Record> {
    /** Object options to choose from by present key */
    private final List<KeyOption<T>> keys = new ArrayList<>();

    private RecordBuilder() {}

    /** Adds a key option to the builder */
    public RecordBuilder<T> key(String key, RecordLoadable<? extends T> loadable) {
      keys.add(new KeyOption<>(key, loadable));
      return this;
    }

    /** Builds the loadable with fixed network logic */
    public RecordLoadable<T> build(Loadable<T> network) {
      if (keys.size() < 2) {
        throw new IllegalStateException("EitherLoadable must have at least 2 options.");
      }
      return new EitherRecord<>(List.copyOf(keys), network);
    }
  }

  /** Option in the record loadable */
  private record KeyOption<T>(String key, RecordLoadable<? extends T> loadable) {}

  /** Record loadable choosing by key presence */
  private record EitherRecord<T extends IAmLoadable.Record>(List<KeyOption<T>> keys, Loadable<T> network) implements RecordLoadable<T> {
    @Override
    public T deserialize(JsonObject json, TypedMap context) {
      for (KeyOption<T> option : keys) {
        if (json.has(option.key)) {
          return option.loadable.deserialize(json, context);
        }
      }
      throw new JsonSyntaxException("JSON must contain one of: " + keys.stream().map(KeyOption::key).collect(Collectors.joining(", ")));
    }

    @SuppressWarnings("unchecked")
    @Override
    public void serializeInto(T object, JsonObject json, TypedMap context) {
      ((RecordLoadable<T>) object.loadable()).serializeInto(object, json, context);
    }

    @Override
    public T decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
      return network.decode(buffer, context);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, T object, TypedMap context) {
      network.encode(buffer, object, context);
    }
  }
}
