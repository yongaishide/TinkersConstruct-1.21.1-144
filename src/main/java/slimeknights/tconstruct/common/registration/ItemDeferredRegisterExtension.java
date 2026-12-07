package slimeknights.tconstruct.common.registration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import slimeknights.mantle.registration.deferred.ItemDeferredRegister;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.PartCastItem;

import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Item register extension returning TConstruct's strongly typed registration objects.
 * <p>
 * Mantle 1.21 returns {@link net.neoforged.neoforge.registries.DeferredItem} from its registers; the TConstruct
 * code base was written against Mantle 1.20 which returned {@link ItemObject}. These helpers restore the typed
 * wrapper without touching the vanilla registration mechanics.
 */
public class ItemDeferredRegisterExtension extends ItemDeferredRegister {
  public ItemDeferredRegisterExtension(String modID) {
    super(modID);
  }

  /** Registers an item returning a typed {@link ItemObject} */
  public <I extends Item> ItemObject<Item, I> registerTyped(String name, Supplier<? extends I> item) {
    return new ItemObject<>(super.register(name, item));
  }

  /** Registers an item returning a typed {@link ItemObject} */
  public <I extends Item> ItemObject<Item, I> registerTyped(String name, Function<ResourceLocation, ? extends I> item) {
    return new ItemObject<>(super.register(name, item));
  }

  /** Registers an item returning a typed {@link ItemObject} */
  public ItemObject<Item, Item> registerTyped(String name, Item.Properties props) {
    return new ItemObject<>(super.register(name, props));
  }

  /** Registers an item returning a typed {@link ItemObject} */
  public ItemObject<Item, Item> registerTyped(String name) {
    return new ItemObject<>(super.register(name));
  }

  /**
   * Registers an enum of items returning a typed {@link EnumObject}. Mantle 1.21 stores the values as vanilla
   * items internally; the cast is safe because every entry was registered from the typed mapper.
   */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, I extends Item> EnumObject<E, I> registerEnumTyped(E[] values, String name, Function<E, ? extends I> mapper) {
    return (EnumObject<E, I>) (EnumObject<?, ?>) super.registerEnum(values, name, mapper::apply);
  }

  /** Registers an enum of items returning a typed {@link EnumObject} (name first) */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, I extends Item> EnumObject<E, I> registerEnumTyped(String name, E[] values, Function<E, ? extends I> mapper) {
    return (EnumObject<E, I>) (EnumObject<?, ?>) super.registerEnum(name, values, mapper::apply);
  }

  /**
   * Registers a set of three cast items at once
   * @param name         Base name of cast
   * @param constructor  Item constructor
   * @return  Object containing casts
   */
  public CastItemObject registerCast(String name, Supplier<? extends Item> constructor) {
    ItemObject<Item, Item> cast = registerTyped(name + "_cast", constructor);
    ItemObject<Item, Item> sandCast = registerTyped(name + "_sand_cast", constructor);
    ItemObject<Item, Item> redSandCast = registerTyped(name + "_red_sand_cast", constructor);
    return new CastItemObject(resource(name), cast, sandCast, redSandCast);
  }

  /**
   * Registers a set of three cast items at once
   * @param name   Base name of cast
   * @param props  Item properties
   * @return  Object containing casts
   */
  public CastItemObject registerCast(String name, Item.Properties props) {
    return registerCast(name, () -> new Item(props));
  }

  /**
   * Registers a set of three cast items at once using the part item cast
   * @param item   Part item base for the cast
   * @param props  Item properties
   * @return  Object containing casts
   */
  public CastItemObject registerCast(ItemObject<Item, ? extends IMaterialItem> item, Item.Properties props) {
    return registerCast(item.id().getPath(), () -> new PartCastItem(props, item));
  }
}
