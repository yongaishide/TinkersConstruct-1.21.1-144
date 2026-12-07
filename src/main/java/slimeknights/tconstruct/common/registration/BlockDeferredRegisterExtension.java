package slimeknights.tconstruct.common.registration;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import slimeknights.mantle.registration.deferred.BlockDeferredRegister;
import slimeknights.mantle.registration.object.BuildingBlockObject;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.registration.object.FenceBuildingBlockObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.mantle.registration.object.MetalItemObject;
import slimeknights.mantle.registration.object.WallBuildingBlockObject;
import slimeknights.tconstruct.common.registration.GeodeItemObject.BudSize;

import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

/** Additional methods in deferred register extension */
@SuppressWarnings("UnusedReturnValue")
public class BlockDeferredRegisterExtension extends BlockDeferredRegister {
  public BlockDeferredRegisterExtension(String modID) {
    super(modID);
  }

  /** Registers a block with a block item, returning the typed item object */
  public <B extends Block> ItemObject<Block, B> registerTyped(String name, Supplier<? extends B> block) {
    return new ItemObject<>(super.register(name, block));
  }

  /** Registers a block with a block item, returning the typed item object */
  public <B extends Block> ItemObject<Block, B> registerTyped(String name, Supplier<? extends B> block, Function<? super B, ? extends BlockItem> item) {
    return new ItemObject<>(super.register(name, block, item));
  }

  /** Registers a block with a block item, returning the typed item object */
  public <B extends Block> ItemObject<Block, B> registerTyped(String name, Function<ResourceLocation, ? extends B> block, Function<? super B, ? extends BlockItem> item) {
    return new ItemObject<>(super.register(name, block, item));
  }

  /** Registers a block with a block item, returning the typed item object */
  public ItemObject<Block, Block> registerTyped(String name, BlockBehaviour.Properties props) {
    return new ItemObject<>(super.register(name, props));
  }

  /** Registers a block from properties with a block item, returning the typed item object */
  public ItemObject<Block, Block> registerTyped(String name, BlockBehaviour.Properties props, Function<? super Block, ? extends BlockItem> item) {
    return new ItemObject<>(super.register(name, props, item));
  }

  /**
   * Registers an enum of blocks with block items, returning a typed enum object. Mantle 1.21 stores the enum as
   * plain blocks internally; the cast is safe because every block was registered from the typed mapper.
   */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, B extends Block> EnumObject<E, B> registerEnumTyped(E[] values, String name, Function<E, ? extends B> mapper, Function<? super B, ? extends BlockItem> item) {
    return (EnumObject<E, B>) (EnumObject<?, ?>) super.registerEnum(values, name, mapper::apply, block -> item.apply((B) block));
  }

  /** Registers an enum of blocks with block items (name first), returning a typed enum object */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, B extends Block> EnumObject<E, B> registerEnumTyped(String name, E[] values, Function<E, ? extends B> mapper, Function<? super B, ? extends BlockItem> item) {
    return (EnumObject<E, B>) (EnumObject<?, ?>) super.registerEnum(name, values, mapper::apply, block -> item.apply((B) block));
  }

  /** Registers an enum of blocks without block items, returning a typed enum object */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, B extends Block> EnumObject<E, B> registerEnumNoItemTyped(E[] values, String name, Function<E, ? extends B> mapper) {
    return (EnumObject<E, B>) (EnumObject<?, ?>) super.registerEnumNoItem(values, name, mapper::apply);
  }

  /** Registers an enum of blocks without block items (name first), returning a typed enum object */
  @SuppressWarnings("unchecked")
  public <E extends Enum<E>, B extends Block> EnumObject<E, B> registerEnumNoItemTyped(String name, E[] values, Function<E, ? extends B> mapper) {
    return (EnumObject<E, B>) (EnumObject<?, ?>) super.registerEnumNoItem(name, values, mapper::apply);
  }

  /** Registers a building block object (block, slab, and stairs) */
  public BuildingBlockObject registerBuilding(String name, Supplier<? extends Block> block, Function<? super Block, ? extends BlockItem> item) {
    DeferredBlock<Block> base = super.register(name, block, item);
    DeferredBlock<SlabBlock> slab = super.register(name + "_slab", () -> new SlabBlock(BlockBehaviour.Properties.ofFullCopy(base.get())), item);
    DeferredBlock<StairBlock> stairs = super.register(name + "_stairs", () -> new StairBlock(base.get().defaultBlockState(), BlockBehaviour.Properties.ofFullCopy(base.get())), item);
    return new BuildingBlockObject(base, slab, stairs);
  }

  /** Registers a wall building block object (block, slab, stairs, and wall) */
  public WallBuildingBlockObject registerWallBuilding(String name, Supplier<? extends Block> block, Function<? super Block, ? extends BlockItem> item) {
    BuildingBlockObject building = registerBuilding(name, block, item);
    DeferredBlock<WallBlock> wall = super.register(name + "_wall", () -> new WallBlock(BlockBehaviour.Properties.ofFullCopy(building.get())), item);
    return new WallBuildingBlockObject(building, wall);
  }

  /** Registers a fence building block object (block, slab, stairs, and fence) */
  /** Registers a fence building block using just properties for the base block */
  public FenceBuildingBlockObject registerFenceBuilding(String name, BlockBehaviour.Properties properties, Function<? super Block, ? extends BlockItem> item) {
    return registerFenceBuilding(name, () -> new Block(properties), item);
  }
  public FenceBuildingBlockObject registerFenceBuilding(String name, Supplier<? extends Block> block, Function<? super Block, ? extends BlockItem> item) {
    BuildingBlockObject building = registerBuilding(name, block, item);
    DeferredBlock<FenceBlock> fence = super.register(name + "_fence", () -> new FenceBlock(BlockBehaviour.Properties.ofFullCopy(building.get())), item);
    return new FenceBuildingBlockObject(building, fence);
  }

  /** Registers a metal block with its ingot and nugget items */
  public MetalItemObject registerMetal(String name, BlockBehaviour.Properties props, Function<? super Block, ? extends BlockItem> blockItem, Item.Properties itemProps) {
    return registerMetal(name, name, () -> new Block(props), blockItem, itemProps);
  }

  /** Registers a metal block with its ingot and nugget items */
  public MetalItemObject registerMetal(String name, Supplier<? extends Block> block, Function<? super Block, ? extends BlockItem> blockItem, Item.Properties itemProps) {
    return registerMetal(name, name, block, blockItem, itemProps);
  }

  /** Registers a metal block with its ingot and nugget items */
  public MetalItemObject registerMetal(String name, String tagName, Supplier<? extends Block> block, Function<? super Block, ? extends BlockItem> blockItem, Item.Properties itemProps) {
    DeferredBlock<Block> metalBlock = super.register(name + "_block", block, blockItem);
    Supplier<Item> itemSupplier = () -> new Item(itemProps);
    DeferredHolder<Item, Item> ingot = itemRegister.register(name + "_ingot", itemSupplier);
    DeferredHolder<Item, Item> nugget = itemRegister.register(name + "_nugget", itemSupplier);
    return new MetalItemObject(tagName, metalBlock, ingot, nugget);
  }

  /**
   * Registers a geode block
   * @param name         Geode name
   * @param color        Color of the geode
   * @param blockSound   Sound of the block and budding block
   * @param props        Item props
   * @return The geode block
   */
  public GeodeItemObject registerGeode(String name, MapColor color, SoundType blockSound, SoundEvent chimeSound, Map<BudSize,SoundType> clusterSounds, int baseLight, Item.Properties props) {
    DeferredHolder<Item, Item> shard = itemRegister.register(name, () -> new Item(props));
    return new GeodeItemObject(shard, this, color, blockSound, chimeSound, clusterSounds, baseLight, props);
  }
}
