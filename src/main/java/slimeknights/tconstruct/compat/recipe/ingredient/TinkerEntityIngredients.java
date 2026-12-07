package slimeknights.tconstruct.compat.recipe.ingredient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import slimeknights.mantle.data.loadable.ErrorFactory;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.recipe.ingredient.EntityIngredient;
import slimeknights.mantle.util.typed.TypedMap;

/**
 * Loadable for {@link EntityIngredient} accepting the 1.20 data format.
 *
 * <p>Official Mantle 1.21 switched to a holder set codec, which cannot read the legacy
 * {@code {"type": "minecraft:pig"}} / {@code {"types": [...]}} / {@code {"tag": "..."}}
 * shapes used by the generated Tinkers' Construct data. Keeping the legacy parser here lets
 * the shipped recipes load unchanged.
 */
public final class TinkerEntityIngredients {
  /** Legacy format loadable for entity ingredients. */
  public static final Loadable<EntityIngredient> LOADABLE = new Loadable<>() {
    @Override
    public EntityIngredient convert(JsonElement element, String key, TypedMap context) {
      List<Holder<EntityType<?>>> holders = new ArrayList<>();
      parse(element, holders, ErrorFactory.JSON_SYNTAX_ERROR);
      return EntityIngredient.of(new ListHolderSet(holders));
    }

    @Override
    public JsonElement serialize(EntityIngredient ingredient, TypedMap context) {
      List<String> names = new ArrayList<>();
      for (EntityType<?> type : ingredient.getTypes()) {
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        if (id != null) {
          names.add(id.toString());
        }
      }
      if (names.size() == 1) {
        JsonObject single = new JsonObject();
        single.addProperty("type", names.get(0));
        return single;
      }
      JsonObject multi = new JsonObject();
      JsonArray array = new JsonArray();
      names.forEach(array::add);
      multi.add("types", array);
      return multi;
    }

    @Override
    public EntityIngredient decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
      return convert(JsonParser.parseString(buffer.readUtf()), "entity", context);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, EntityIngredient ingredient, TypedMap context) {
      buffer.writeUtf(serialize(ingredient, context).toString());
    }
  };

  private static void parse(JsonElement element, List<Holder<EntityType<?>>> out, ErrorFactory error) {
    if (element.isJsonArray()) {
      for (JsonElement child : element.getAsJsonArray()) {
        parse(child, out, error);
      }
      return;
    }
    if (element.isJsonPrimitive()) {
      addName(element.getAsString(), out, error);
      return;
    }
    if (!element.isJsonObject()) {
      throw error.create("Expected an entity ingredient, got " + element);
    }
    JsonObject object = element.getAsJsonObject();
    if (object.has("tag")) {
      addTag(object.get("tag").getAsString(), out);
    } else if (object.has("type")) {
      addName(object.get("type").getAsString(), out, error);
    } else if (object.has("types")) {
      for (JsonElement child : object.getAsJsonArray("types")) {
        addName(child.getAsString(), out, error);
      }
    } else if (object.has("entities")) {
      parse(object.get("entities"), out, error);
    } else {
      throw error.create("Unknown entity ingredient " + object);
    }
  }

  private static void addName(String name, List<Holder<EntityType<?>>> out, ErrorFactory error) {
    if (name.startsWith("#")) {
      addTag(name.substring(1), out);
      return;
    }
    ResourceLocation id = ResourceLocation.tryParse(name);
    if (id == null) {
      throw error.create("Invalid entity id " + name);
    }
    Optional<Holder.Reference<EntityType<?>>> holder = BuiltInRegistries.ENTITY_TYPE.getHolder(id);
    if (holder.isEmpty()) {
      throw error.create("Unknown entity type " + id);
    }
    out.add(holder.get());
  }

  private static void addTag(String name, List<Holder<EntityType<?>>> out) {
    ResourceLocation id = ResourceLocation.tryParse(name);
    if (id == null) {
      return;
    }
    BuiltInRegistries.ENTITY_TYPE.getTag(TagKey.create(Registries.ENTITY_TYPE, id)).ifPresent(set -> set.forEach(out::add));
  }

  /** Simple holder set backed by a list, used to combine direct entries and tag entries. */
  private record ListHolderSet(List<Holder<EntityType<?>>> holders) implements HolderSet<EntityType<?>> {
    @Override
    public java.util.Iterator<Holder<EntityType<?>>> iterator() {
      return holders.iterator();
    }

    @Override
    public Stream<Holder<EntityType<?>>> stream() {
      return holders.stream();
    }

    @Override
    public int size() {
      return holders.size();
    }

    @Override
    public Either<TagKey<EntityType<?>>, List<Holder<EntityType<?>>>> unwrap() {
      return Either.right(holders);
    }

    @Override
    public Optional<Holder<EntityType<?>>> getRandomElement(RandomSource random) {
      return holders.isEmpty() ? Optional.empty() : Optional.of(holders.get(random.nextInt(holders.size())));
    }

    @Override
    public Holder<EntityType<?>> get(int index) {
      return holders.get(index);
    }

    @Override
    public boolean contains(Holder<EntityType<?>> holder) {
      return holders.contains(holder);
    }

    @Override
    public boolean canSerializeIn(net.minecraft.core.HolderOwner<EntityType<?>> owner) {
      return true;
    }

    @Override
    public Optional<TagKey<EntityType<?>>> unwrapKey() {
      return Optional.empty();
    }
  }

  private TinkerEntityIngredients() {}
}
