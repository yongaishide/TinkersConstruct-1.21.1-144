package slimeknights.tconstruct.compat.recipe.ingredient;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.util.typed.TypedMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Simple displayable ingredient type for fluids. Reimplementation of the pre-1.21 Mantle class on top of the
 * official loadable API.
 */
@SuppressWarnings({"unused", "ClassEscapesDefinedScope"})
public abstract class FluidIngredient {
  /** Empty fluid ingredient, matching empty stacks. */
  public static final FluidMatch EMPTY = new FluidMatch(Fluids.EMPTY, 0);

  /** Loadable for any fluid ingredient. Supports single fluid, tag, compound arrays, and legacy name fields. */
  public static final Loadable<FluidIngredient> LOADABLE = new FluidIngredientLoadable();
  /** Loadable used for network transfer of fluid ingredients. */
  private static final Loadable<FluidIngredient> NETWORK = LOADABLE;

  /* Constructors */

  /**
   * Creates a new ingredient using the given fluid and amount
   * @param fluid   Fluid to check
   * @param amount  Minimum fluid amount
   * @return  Fluid ingredient for this fluid
   */
  public static FluidMatch of(Fluid fluid, int amount) {
    if (fluid == Fluids.EMPTY || amount <= 0) {
      return EMPTY;
    }
    return new FluidMatch(fluid, amount);
  }

  /**
   * Creates a new ingredient using the given fluidstack
   * @param stack  Fluid stack
   * @return  Fluid ingredient for this fluid stack
   */
  public static FluidIngredient of(FluidStack stack) {
    return of(stack.getFluid(), stack.getAmount());
  }

  /**
   * Creates a new fluid ingredient from the given tag
   * @param fluid   Fluid tag
   * @param amount  Minimum fluid amount
   * @return  Fluid ingredient from a tag
   */
  public static TagMatch of(TagKey<Fluid> fluid, int amount) {
    return new TagMatch(fluid, amount);
  }

  /**
   * Creates a new compound ingredient from the given list of ingredients
   * @param ingredients  Ingredient list
   * @return  Compound ingredient
   */
  public static FluidIngredient of(FluidIngredient... ingredients) {
    return of(List.of(ingredients));
  }

  /**
   * Creates a new compound ingredient from the given list of ingredients
   * @param ingredients  Ingredient list
   * @return  Compound ingredient
   */
  public static FluidIngredient of(List<FluidIngredient> ingredients) {
    if (ingredients.size() == 1) {
      return ingredients.get(0);
    }
    return new Compound(ingredients);
  }


  /** Cached list of display fluids */
  private List<FluidStack> displayFluids;

  /**
   * Checks if the given fluid matches this ingredient
   * @param fluid  Fluid to check
   * @return  True if the fluid matches
   */
  public abstract boolean test(Fluid fluid);

  /**
   * Gets the amount of the given fluid needed for the recipe
   * @param fluid  Fluid to check
   * @return  Amount of the fluid needed
   */
  public abstract int getAmount(Fluid fluid);

  /**
   * Checks if the given fluid stack argument matches this ingredient
   * @param stack  Fluid stack to check
   * @return  True if the fluid matches this ingredient and the amount is equal or greater than this
   */
  public boolean test(FluidStack stack) {
    Fluid fluid = stack.getFluid();
    return stack.getAmount() >= getAmount(fluid) && test(stack.getFluid());
  }

  /**
   * Gets a list of fluid stacks contained in this ingredient for display
   * @return  List of fluid stacks for this ingredient
   */
  public List<FluidStack> getFluids() {
    if (displayFluids == null) {
      displayFluids = getAllFluids().stream().filter(stack -> {
        Fluid fluid = stack.getFluid();
        return fluid.isSource(fluid.defaultFluidState());
      }).collect(Collectors.toList());
    }
    return displayFluids;
  }

  /**
   * Gets a list of fluid stacks contained in this ingredient for networking, may include flowing fluids
   * @return  List of fluid stacks for this ingredient
   */
  protected abstract List<FluidStack> getAllFluids();

  /**
   * Serializes the Fluid Ingredient into JSON
   * @return  FluidIngredient JSON
   */
  public JsonElement serialize() {
    return LOADABLE.serialize(this);
  }


  /**
   * Fluid ingredient that matches a single fluid
   */
  @AllArgsConstructor(access = AccessLevel.PRIVATE)
  private static class FluidMatch extends FluidIngredient {

    private final Fluid fluid;
    private final int amount;

    @Override
    public boolean test(Fluid fluid) {
      return fluid == this.fluid;
    }

    @Override
    public int getAmount(Fluid fluid) {
      return amount;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      return Collections.singletonList(new FluidStack(fluid, amount));
    }
  }

  /**
   * Fluid ingredient that matches a tag
   */
  @AllArgsConstructor
  private static class TagMatch extends FluidIngredient {
    private final TagKey<Fluid> tag;
    private final int amount;

    @SuppressWarnings("deprecation")
    @Override
    public boolean test(Fluid fluid) {
      return fluid.is(tag);
    }

    @Override
    public int getAmount(Fluid fluid) {
      return amount;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      List<FluidStack> stacks = new ArrayList<>();
      BuiltInRegistries.FLUID.getTag(tag).ifPresent(named -> {
        for (Holder<Fluid> holder : named) {
          stacks.add(new FluidStack(holder.value(), amount));
        }
      });
      return stacks;
    }
  }

  /**
   * Fluid ingredient that matches a list of ingredients
   */
  @RequiredArgsConstructor
  private static class Compound extends FluidIngredient {
    private final List<FluidIngredient> ingredients;

    @Override
    public boolean test(Fluid fluid) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(fluid)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public boolean test(FluidStack stack) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(stack)) {
          return true;
        }
      }
      return false;
    }

    @Override
    public int getAmount(Fluid fluid) {
      for (FluidIngredient ingredient : ingredients) {
        if (ingredient.test(fluid)) {
          return ingredient.getAmount(fluid);
        }
      }
      return 0;
    }

    @Override
    public List<FluidStack> getAllFluids() {
      return ingredients.stream()
                        .flatMap(ingredient -> ingredient.getFluids().stream())
                        .collect(Collectors.toList());
    }
  }

  /** Loadable implementation for fluid ingredients. */
  private static final class FluidIngredientLoadable implements Loadable<FluidIngredient> {
    private static final Gson GSON = new Gson();

    @Override
    public FluidIngredient convert(JsonElement element, String key, TypedMap context) {
      if (element.isJsonArray()) {
        List<FluidIngredient> ingredients = new ArrayList<>();
        for (JsonElement child : element.getAsJsonArray()) {
          ingredients.add(convert(child, key, context));
        }
        return of(ingredients);
      }
      if (element.isJsonPrimitive()) {
        return of(parseFluid(element.getAsString(), key), 1);
      }
      if (!element.isJsonObject()) {
        throw new JsonParseException("Expected fluid ingredient at '" + key + "'");
      }
      JsonObject json = element.getAsJsonObject();
      int amount = json.has("amount") ? json.get("amount").getAsInt() : 1;
      if (json.has("tag")) {
        TagKey<Fluid> tag = TagKey.create(BuiltInRegistries.FLUID.key(), ResourceLocation.parse(json.get("tag").getAsString()));
        return of(tag, amount);
      }
      String fluidName = json.has("fluid") ? json.get("fluid").getAsString()
        : json.has("name") ? json.get("name").getAsString() : null;
      if (fluidName == null) {
        throw new JsonParseException("Missing fluid or tag at '" + key + "'");
      }
      return of(parseFluid(fluidName, key), amount);
    }

    private static Fluid parseFluid(String name, String key) {
      ResourceLocation id = ResourceLocation.tryParse(name);
      if (id == null) {
        throw new JsonParseException("Invalid fluid '" + name + "' at '" + key + "'");
      }
      Fluid fluid = BuiltInRegistries.FLUID.get(id);
      if (fluid == null) {
        throw new JsonParseException("Unknown fluid '" + name + "' at '" + key + "'");
      }
      return fluid;
    }

    @Override
    public JsonElement serialize(FluidIngredient object, TypedMap context) {
      if (object instanceof FluidMatch match) {
        JsonObject json = new JsonObject();
        json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(match.fluid).toString());
        json.addProperty("amount", match.amount);
        return json;
      }
      if (object instanceof TagMatch match) {
        JsonObject json = new JsonObject();
        json.addProperty("tag", match.tag.location().toString());
        json.addProperty("amount", match.amount);
        return json;
      }
      JsonArray array = new JsonArray();
      for (FluidStack stack : object.getAllFluids()) {
        JsonObject json = new JsonObject();
        json.addProperty("fluid", BuiltInRegistries.FLUID.getKey(stack.getFluid()).toString());
        json.addProperty("amount", stack.getAmount());
        array.add(json);
      }
      return array;
    }

    @Override
    public FluidIngredient decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
      return convert(JsonParser.parseString(buffer.readUtf()), "fluid", context);
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, FluidIngredient value, TypedMap context) {
      buffer.writeUtf(GSON.toJson(serialize(value, context)));
    }
  }
}
