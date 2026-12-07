package slimeknights.tconstruct.smeltery;

import slimeknights.tconstruct.compat.recipe.helper.TinkerLoadableSerializer;

import static slimeknights.tconstruct.library.tools.definition.ModifiableArmorMaterial.ARMOR_TYPES;

import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import net.minecraft.world.item.CreativeModeTab.Output;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockBehaviour.StatePredicate;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import slimeknights.mantle.block.GaugeBlock;
import slimeknights.mantle.recipe.helper.LoadableRecipeSerializer;
import slimeknights.tconstruct.compat.recipe.helper.TinkerRecipeSerializers;
import slimeknights.tconstruct.compat.recipe.helper.TypeAwareRecipeSerializer;
import slimeknights.mantle.registration.object.BuildingBlockObject;
import slimeknights.mantle.registration.object.EnumObject;
import slimeknights.mantle.registration.object.FenceBuildingBlockObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.mantle.registration.object.WallBuildingBlockObject;
import slimeknights.mantle.util.RetexturedHelper;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.common.TinkerModule;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.common.registration.CastItemObject;
import slimeknights.tconstruct.fluids.TinkerFluids;
import slimeknights.tconstruct.library.recipe.FluidValues;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.alloying.AlloyRecipe;
import slimeknights.tconstruct.library.recipe.casting.CastDuplicationRecipe;
import slimeknights.tconstruct.library.recipe.casting.ItemCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.PotionCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.RetexturedCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.TipClearingCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.TippingCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.container.ContainerFillingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.CompositeCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.MaterialFluidRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.PartSwapCastingRecipe;
import slimeknights.tconstruct.library.recipe.casting.material.ToolCastingRecipe;
import slimeknights.tconstruct.library.recipe.entitymelting.EntityMeltingRecipe;
import slimeknights.tconstruct.library.recipe.fuel.MeltingFuel;
import slimeknights.tconstruct.library.recipe.melting.DamageableMeltingRecipe;
import slimeknights.tconstruct.library.recipe.melting.MaterialMeltingRecipe;
import slimeknights.tconstruct.library.recipe.melting.MeltingRecipe;
import slimeknights.tconstruct.library.recipe.melting.OreMeltingRecipe;
import slimeknights.tconstruct.library.recipe.molding.MoldingRecipe;
import slimeknights.tconstruct.library.tools.part.PartCastItem;
import slimeknights.tconstruct.shared.TinkerCommons;
import slimeknights.tconstruct.shared.block.ClearGlassPaneBlock;
import slimeknights.tconstruct.shared.block.PlaceBlockDispenserBehavior;
import slimeknights.tconstruct.shared.block.SoulGlassPaneBlock;
import slimeknights.tconstruct.smeltery.block.CastingBasinBlock;
import slimeknights.tconstruct.smeltery.block.CastingTableBlock;
import slimeknights.tconstruct.smeltery.block.CastingTankBlock;
import slimeknights.tconstruct.smeltery.block.ChannelBlock;
import slimeknights.tconstruct.smeltery.block.FaucetBlock;
import slimeknights.tconstruct.smeltery.block.FluidCannonBlock;
import slimeknights.tconstruct.smeltery.block.KnightMetalFluidCannonBlock;
import slimeknights.tconstruct.smeltery.block.ProxyTankBlock;
import slimeknights.tconstruct.smeltery.block.RenderingGaugeBlock;
import slimeknights.tconstruct.smeltery.block.SearedLanternBlock;
import slimeknights.tconstruct.smeltery.block.component.RetexturedOrientableSmelteryBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedDrainBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedDuctBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedGlassBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedLadderBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedPillarBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedSoulGlassBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock;
import slimeknights.tconstruct.smeltery.block.component.SearedTankBlock.TankType;
import slimeknights.tconstruct.smeltery.block.component.SearedTintedGlassBlock;
import slimeknights.tconstruct.smeltery.block.controller.AlloyerBlock;
import slimeknights.tconstruct.smeltery.block.controller.ControllerBlock;
import slimeknights.tconstruct.smeltery.block.controller.FoundryControllerBlock;
import slimeknights.tconstruct.smeltery.block.controller.HeaterBlock;
import slimeknights.tconstruct.smeltery.block.controller.MelterBlock;
import slimeknights.tconstruct.smeltery.block.controller.SmelteryControllerBlock;
import slimeknights.tconstruct.smeltery.block.entity.CastingBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.CastingTankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.ChannelBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.FaucetBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.FluidCannonBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.GaugeBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.HeaterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.LanternBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.ProxyTankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.DrainBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.DuctBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryComponentBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity.ChuteBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.component.SmelteryInputOutputBlockEntity.SmelteryFluidIO;
import slimeknights.tconstruct.smeltery.block.entity.component.TankBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.AlloyerBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.FoundryBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.MelterBlockEntity;
import slimeknights.tconstruct.smeltery.block.entity.controller.SmelteryBlockEntity;
import slimeknights.tconstruct.smeltery.item.CopperCanItem;
import slimeknights.tconstruct.smeltery.item.CopperCanFluidHandler;
import slimeknights.tconstruct.smeltery.item.DummyMaterialItem;
import slimeknights.tconstruct.smeltery.item.TankItem;
import slimeknights.tconstruct.smeltery.item.TankItemFluidHandler;
import slimeknights.tconstruct.smeltery.menu.AlloyerContainerMenu;
import slimeknights.tconstruct.smeltery.menu.HeatingStructureContainerMenu;
import slimeknights.tconstruct.smeltery.menu.MelterContainerMenu;
import slimeknights.tconstruct.smeltery.menu.SingleItemContainerMenu;
import slimeknights.tconstruct.tools.TinkerToolParts;

import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

import static slimeknights.mantle.Mantle.commonResource;

/**
 * Contains logic for the multiblocks in the mod
 */
@SuppressWarnings("unused")
public final class TinkerSmeltery extends TinkerModule {
  /** Predicate for something that never happens */
  private static final StatePredicate NEVER = (state, level, pos) -> false;
  /** Creative tab for smeltery, all contents related to the multiblocks */
  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> tabSmeltery = CREATIVE_TABS.register(
    "smeltery", () -> CreativeModeTab.builder().title(TConstruct.makeTranslation("itemGroup", "smeltery"))
                                     .icon(() -> new ItemStack(TinkerSmeltery.smelteryController))
                                     .displayItems(TinkerSmeltery::addTabItems)
                                     .withTabsBefore(TinkerToolParts.tabToolParts.getId())
                                     .build());

  /* Bricks */
  /* Crafting related items */
  public static final ItemObject<Block, Block> grout = BLOCKS.registerTyped("grout", builder(MapColor.COLOR_LIGHT_GRAY, SoundType.SAND).instrument(NoteBlockInstrument.SNARE).strength(3.0f).friction(0.8F), TOOLTIP_BLOCK_ITEM);
  public static final ItemObject<Block, Block> netherGrout = BLOCKS.registerTyped("nether_grout", builder(MapColor.COLOR_BROWN, SoundType.SOUL_SOIL).instrument(NoteBlockInstrument.SNARE).strength(3.0f).friction(0.8F), TOOLTIP_BLOCK_ITEM);

  // seared blocks
  public static final BuildingBlockObject searedStone, searedPaver;
  public static final WallBuildingBlockObject searedCobble, searedBricks;
  public static final ItemObject<Block, Block> searedCrackedBricks, searedFancyBricks, searedTriangleBricks;
  static {
    Properties properties = searedSolidProps(1);
    Supplier<SearedBlock> searedBlock = () -> new SearedBlock(properties, false);
    searedStone = BLOCKS.registerBuilding("seared_stone", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedCobble = BLOCKS.registerWallBuilding("seared_cobble", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedPaver = BLOCKS.registerBuilding("seared_paver", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedBricks = BLOCKS.registerWallBuilding("seared_bricks", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedCrackedBricks = BLOCKS.registerTyped("seared_cracked_bricks", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedFancyBricks = BLOCKS.registerTyped("seared_fancy_bricks", searedBlock, TOOLTIP_BLOCK_ITEM);
    searedTriangleBricks = BLOCKS.registerTyped("seared_triangle_bricks", searedBlock, TOOLTIP_BLOCK_ITEM);
  }
  public static final ItemObject<Block, Block> searedLamp = BLOCKS.registerTyped("seared_lamp", () -> new SearedBlock(searedSolidProps(1).lightLevel(state -> 15), false), TOOLTIP_BLOCK_ITEM);

  // scorched blocks
  public static final ItemObject<Block, Block> scorchedStone, polishedScorchedStone, chiseledScorchedBricks;
  public static final FenceBuildingBlockObject scorchedBricks;
  public static final BuildingBlockObject scorchedRoad;
  static {
    Properties properties = scorchedSolidProps(1);
    Supplier<SearedPillarBlock> pillar = () -> new SearedPillarBlock(properties, false);
    scorchedStone = BLOCKS.registerTyped("scorched_stone", pillar, TOOLTIP_BLOCK_ITEM);
    polishedScorchedStone = BLOCKS.registerTyped("polished_scorched_stone", pillar, TOOLTIP_BLOCK_ITEM);
    Supplier<SearedBlock> block = () -> new SearedBlock(properties, false);
    scorchedBricks = BLOCKS.registerFenceBuilding("scorched_bricks", block, TOOLTIP_BLOCK_ITEM);
    scorchedRoad = BLOCKS.registerBuilding("scorched_road", block, TOOLTIP_BLOCK_ITEM);
    chiseledScorchedBricks = BLOCKS.registerTyped("chiseled_scorched_bricks", block, TOOLTIP_BLOCK_ITEM);
  }
  public static final ItemObject<Block, Block> scorchedLamp = BLOCKS.registerTyped("scorched_lamp", () -> new SearedBlock(scorchedSolidProps(1).lightLevel(state -> 15), false), TOOLTIP_BLOCK_ITEM);

  // glass
  public static final ItemObject<Block, SearedGlassBlock> searedGlass, scorchedGlass;
  public static final ItemObject<Block, ClearGlassPaneBlock> searedGlassPane, scorchedGlassPane;
  public static final ItemObject<Block, SearedTintedGlassBlock> searedTintedGlass, scorchedTintedGlass;
  static {
    Properties seared = searedNonSolidProps(SoundType.GLASS);
    searedGlass = BLOCKS.registerTyped("seared_glass", () -> new SearedGlassBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedGlassPane = BLOCKS.registerTyped("seared_glass_pane", () -> new ClearGlassPaneBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedTintedGlass = BLOCKS.registerTyped("seared_tinted_glass", () -> new SearedTintedGlassBlock(seared), TOOLTIP_BLOCK_ITEM);

    Properties scorched = scorchedNonSolidProps(SoundType.GLASS);
    scorchedGlass = BLOCKS.registerTyped("scorched_glass", () -> new SearedGlassBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedTintedGlass = BLOCKS.registerTyped("scorched_tinted_glass", () -> new SearedTintedGlassBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedGlassPane = BLOCKS.registerTyped("scorched_glass_pane", () -> new ClearGlassPaneBlock(scorched), TOOLTIP_BLOCK_ITEM);
  }
  // soul glass
  public static final ItemObject<Block, SearedSoulGlassBlock> searedSoulGlass, scorchedSoulGlass;
  public static final ItemObject<Block, SoulGlassPaneBlock> searedSoulGlassPane, scorchedSoulGlassPane;
  static {
    Properties seared = searedNonSolidProps(SoundType.GLASS).noCollission().speedFactor(0.1f).isViewBlocking((state, getter, pos) -> true);
    searedSoulGlass = BLOCKS.registerTyped("seared_soul_glass", () -> new SearedSoulGlassBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedSoulGlassPane = BLOCKS.registerTyped("seared_soul_glass_pane", () -> new SoulGlassPaneBlock(seared), TOOLTIP_BLOCK_ITEM);

    Properties scorched = scorchedNonSolidProps(SoundType.GLASS).noCollission().speedFactor(0.1f).isViewBlocking((state, getter, pos) -> true);
    scorchedSoulGlass = BLOCKS.registerTyped("scorched_soul_glass", () -> new SearedSoulGlassBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedSoulGlassPane = BLOCKS.registerTyped("scorched_soul_glass_pane", () -> new SoulGlassPaneBlock(scorched), TOOLTIP_BLOCK_ITEM);
  }

  // peripherals
  public static final ItemObject<Block, Block> searedDrain, searedDuct, searedChute;
  public static final ItemObject<Block, Block> scorchedDrain, scorchedDuct, scorchedChute;
  static {
    Properties seared = searedSolidProps(2);
    searedDrain = BLOCKS.registerTyped("seared_drain", () -> new SearedDrainBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedDuct = BLOCKS.registerTyped("seared_duct", () -> new SearedDuctBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedChute = BLOCKS.registerTyped("seared_chute", () -> new RetexturedOrientableSmelteryBlock(seared, ChuteBlockEntity::new), TOOLTIP_BLOCK_ITEM);

    Properties scorched = scorchedSolidProps(3);
    scorchedDrain = BLOCKS.registerTyped("scorched_drain", () -> new SearedDrainBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedDuct = BLOCKS.registerTyped("scorched_duct", () -> new SearedDuctBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedChute = BLOCKS.registerTyped("scorched_chute", () -> new RetexturedOrientableSmelteryBlock(scorched, ChuteBlockEntity::new), TOOLTIP_BLOCK_ITEM);
  }

  // non-solid blocks
  public static final ItemObject<Block, SearedLadderBlock> searedLadder, scorchedLadder;
  public static final ItemObject<Block, FaucetBlock> searedFaucet, scorchedFaucet;
  public static final ItemObject<Block, ChannelBlock> searedChannel, scorchedChannel;
  public static final ItemObject<Block, CastingBasinBlock> searedBasin, scorchedBasin;
  public static final ItemObject<Block, CastingTableBlock> searedTable, scorchedTable;
  public static final ItemObject<Block, ProxyTankBlock> scorchedProxyTank;
  static {
    Properties seared = searedNonSolidProps(SoundType.METAL);
    searedLadder = BLOCKS.registerTyped("seared_ladder", () -> new SearedLadderBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedFaucet = BLOCKS.registerTyped("seared_faucet", () -> new FaucetBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedChannel = BLOCKS.registerTyped("seared_channel", () -> new ChannelBlock(seared), TOOLTIP_BLOCK_ITEM);
    searedBasin = BLOCKS.registerTyped("seared_basin", () -> new CastingBasinBlock(seared, false), TOOLTIP_BLOCK_ITEM);
    searedTable = BLOCKS.registerTyped("seared_table", () -> new CastingTableBlock(seared, false), TOOLTIP_BLOCK_ITEM);

    Properties scorched = scorchedNonSolidProps(SoundType.BASALT);
    scorchedLadder = BLOCKS.registerTyped("scorched_ladder", () -> new SearedLadderBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedFaucet = BLOCKS.registerTyped("scorched_faucet", () -> new FaucetBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedChannel = BLOCKS.registerTyped("scorched_channel", () -> new ChannelBlock(scorched), TOOLTIP_BLOCK_ITEM);
    scorchedBasin = BLOCKS.registerTyped("scorched_basin", () -> new CastingBasinBlock(scorched, true), TOOLTIP_BLOCK_ITEM);
    scorchedTable = BLOCKS.registerTyped("scorched_table", () -> new CastingTableBlock(scorched, true), TOOLTIP_BLOCK_ITEM);
    scorchedProxyTank = BLOCKS.registerTyped("scorched_proxy_tank", () -> new ProxyTankBlock(scorched), TOOLTIP_BLOCK_ITEM);
  }

  // tank
  public static final EnumObject<TankType,SearedTankBlock> searedTank, scorchedTank;
  public static final ItemObject<Block, CastingTankBlock> searedCastingTank;
  public static final ItemObject<Block, FluidCannonBlock> searedFluidCannon, scorchedFluidCannon, endFluidCannon;
  public static final ItemObject<Block, SearedLanternBlock> searedLantern, scorchedLantern;
  static {
    Function<Block, BlockItem> tankItem = b -> new TankItem(b, ITEM_PROPS, true);
    Function<Block, BlockItem> lanternItem = b -> new TankItem(b, ITEM_PROPS, false);
    // seared
    Properties seared = searedNonSolidProps(SoundType.METAL).lightLevel(SearedTankBlock.LIGHT_GETTER);
    searedTank = BLOCKS.registerEnumTyped("seared", SearedTankBlock.TankType.values(), type -> new SearedTankBlock(seared, type.getCapacity(), PushReaction.DESTROY), tankItem);
    searedCastingTank = BLOCKS.registerTyped("seared_casting_tank", () -> new CastingTankBlock(seared), b -> new TankItem(b, ITEM_PROPS, true));
    searedFluidCannon = BLOCKS.registerTyped("seared_fluid_cannon", () -> new FluidCannonBlock(seared, FluidType.BUCKET_VOLUME * 2, 1.0f, 1.1f, 6.0f), tankItem);
    searedLantern = BLOCKS.registerTyped("seared_lantern", () -> new SearedLanternBlock(searedNonSolidProps(SoundType.LANTERN).lightLevel(SearedTankBlock.LIGHT_GETTER), FluidValues.LANTERN_CAPACITY), lanternItem);
    // scorched
    Properties scorched = scorchedNonSolidProps(SoundType.BASALT).lightLevel(SearedTankBlock.LIGHT_GETTER);
    scorchedTank = BLOCKS.registerEnumTyped("scorched", SearedTankBlock.TankType.values(), type -> new SearedTankBlock(scorched, type.getCapacity(), PushReaction.DESTROY), tankItem);
    scorchedFluidCannon = BLOCKS.registerTyped("scorched_fluid_cannon", () -> new FluidCannonBlock(scorched, FluidType.BUCKET_VOLUME * 2, 2.0f, 1.5f, 7.0f), tankItem);
    scorchedLantern = BLOCKS.registerTyped("scorched_lantern", () -> new SearedLanternBlock(scorchedNonSolidProps(SoundType.LANTERN).lightLevel(SearedTankBlock.LIGHT_GETTER), FluidValues.LANTERN_CAPACITY), lanternItem);
    // end
    endFluidCannon = BLOCKS.registerTyped("end_fluid_cannon", () -> new KnightMetalFluidCannonBlock(seared, FluidType.BUCKET_VOLUME * 4, 1.5f, 3.0f, 6.0f), tankItem);
  }

  // utility
  public static final ItemObject<Block, GaugeBlock> copperGauge, obsidianGauge;
  static {
    Properties gaugeProperties = Properties.of().mapColor(MapColor.NONE).pushReaction(PushReaction.DESTROY).noCollission().strength(0.5F).noOcclusion().requiresCorrectToolForDrops();
    copperGauge = BLOCKS.registerTyped("copper_gauge", () -> new GaugeBlock(gaugeProperties), TOOLTIP_BLOCK_ITEM);
    obsidianGauge = BLOCKS.registerTyped("obsidian_gauge", () -> new RenderingGaugeBlock(gaugeProperties), TOOLTIP_BLOCK_ITEM);
  }

  // controllers
  public static final ItemObject<Block, SmelteryControllerBlock> smelteryController;
  public static final ItemObject<Block, FoundryControllerBlock> foundryController;
  // tiny
  public static final ItemObject<Block, MelterBlock> searedMelter;
  public static final ItemObject<Block, HeaterBlock> searedHeater;
  public static final ItemObject<Block, AlloyerBlock> scorchedAlloyer;
  static {
    Supplier<Properties> seared = () -> builder(MapColor.COLOR_GRAY, SoundType.METAL).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(8.0F, 28F).lightLevel(s -> s.getValue(ControllerBlock.ACTIVE) ? 13 : 0);
    Supplier<Properties> scorched = () -> builder(MapColor.TERRACOTTA_BROWN, SoundType.BASALT).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().strength(9.0F, 35f).lightLevel(s -> s.getValue(ControllerBlock.ACTIVE) ? 13 : 0);
    smelteryController = BLOCKS.registerTyped("smeltery_controller", () -> new SmelteryControllerBlock(seared.get()),  TOOLTIP_BLOCK_ITEM);
    foundryController = BLOCKS.registerTyped("foundry_controller", () -> new FoundryControllerBlock(scorched.get()),  TOOLTIP_BLOCK_ITEM);
    // tiny
    searedMelter = BLOCKS.registerTyped("seared_melter", () -> new MelterBlock(seared.get().noOcclusion()), TOOLTIP_BLOCK_ITEM);
    searedHeater = BLOCKS.registerTyped("seared_heater", () -> new HeaterBlock(seared.get()), TOOLTIP_BLOCK_ITEM);
    scorchedAlloyer = BLOCKS.registerTyped("scorched_alloyer", () -> new AlloyerBlock(scorched.get().noOcclusion()), TOOLTIP_BLOCK_ITEM);
  }

  /*
   * Tile entities
   */
  // smeltery
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelteryComponentBlockEntity>> smelteryComponent = BLOCK_ENTITIES.register("smeltery_component", SmelteryComponentBlockEntity::new, set -> {
    // seared
    set.addAll(searedStone.values());
    set.addAll(searedCobble.values());
    set.addAll(searedBricks.values());
    set.addAll(searedPaver.values());
    set.add(searedCrackedBricks.get(), searedFancyBricks.get(), searedTriangleBricks.get(), searedLadder.get(), searedLamp.get(), searedGlass.get(), searedSoulGlass.get(), searedTintedGlass.get());
    // scorched
    set.add(scorchedStone.get(), polishedScorchedStone.get(), chiseledScorchedBricks.get(), scorchedLadder.get(), scorchedLamp.get(), scorchedGlass.get(), scorchedSoulGlass.get(), scorchedTintedGlass.get());
    set.addAll(scorchedBricks.values());
    set.addAll(scorchedRoad.values());
  });
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelteryFluidIO>> drain = BLOCK_ENTITIES.register("drain", DrainBlockEntity::new, set -> set.add(searedDrain.get(), scorchedDrain.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChuteBlockEntity>> chute = BLOCK_ENTITIES.register("chute", ChuteBlockEntity::new, set -> set.add(searedChute.get(), scorchedChute.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DuctBlockEntity>> duct = BLOCK_ENTITIES.register("duct", DuctBlockEntity::new, set -> set.add(searedDuct.get(), scorchedDuct.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<TankBlockEntity>> tank = BLOCK_ENTITIES.register("tank", TankBlockEntity::new, set -> {
    set.addAll(searedTank.values());
    set.addAll(scorchedTank.values());
  });
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FluidCannonBlockEntity>> fluidCannon = BLOCK_ENTITIES.register("fluid_cannon", FluidCannonBlockEntity::new, set -> set.add(searedFluidCannon.get(), scorchedFluidCannon.get(), endFluidCannon.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LanternBlockEntity>> lantern = BLOCK_ENTITIES.register("lantern", LanternBlockEntity::new, set -> set.add(searedLantern.get(), scorchedLantern.get()));
  // controller
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MelterBlockEntity>> melter = BLOCK_ENTITIES.register("melter", MelterBlockEntity::new, searedMelter);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmelteryBlockEntity>> smeltery = BLOCK_ENTITIES.register("smeltery", SmelteryBlockEntity::new, smelteryController);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FoundryBlockEntity>> foundry = BLOCK_ENTITIES.register("foundry", FoundryBlockEntity::new, foundryController);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HeaterBlockEntity>> heater = BLOCK_ENTITIES.register("heater", HeaterBlockEntity::new, searedHeater);
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AlloyerBlockEntity>> alloyer = BLOCK_ENTITIES.register("alloyer", AlloyerBlockEntity::new, scorchedAlloyer);
  // fluid transfer
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<FaucetBlockEntity>> faucet = BLOCK_ENTITIES.register("faucet", FaucetBlockEntity::new, set -> set.add(searedFaucet.get(), scorchedFaucet.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChannelBlockEntity>> channel = BLOCK_ENTITIES.register("channel", ChannelBlockEntity::new, set -> set.add(searedChannel.get(), scorchedChannel.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GaugeBlockEntity>> gauge = BLOCK_ENTITIES.register("gauge", GaugeBlockEntity::new, obsidianGauge);
  // casting
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingBlockEntity>> basin = BLOCK_ENTITIES.register("basin", CastingBlockEntity.Basin::new, set -> set.add(searedBasin.get(), scorchedBasin.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingBlockEntity>> table = BLOCK_ENTITIES.register("table", CastingBlockEntity.Table::new, set -> set.add(searedTable.get(), scorchedTable.get()));
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ProxyTankBlockEntity>> proxyTank = BLOCK_ENTITIES.register("proxy_tank", ProxyTankBlockEntity::new, scorchedProxyTank);
  // casting tank
  public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CastingTankBlockEntity>> castingTank = BLOCK_ENTITIES.register("casting_tank", CastingTankBlockEntity::new, set -> set.add(searedCastingTank.get()));

  /*
   * Items
   */
  public static final ItemObject<Item, Item> searedBrick = ITEMS.registerTyped("seared_brick", ITEM_PROPS);
  public static final ItemObject<Item, Item> scorchedBrick = ITEMS.registerTyped("scorched_brick", ITEM_PROPS);
  public static final ItemObject<Item, Item> copperCan = ITEMS.registerTyped("copper_can", () -> new CopperCanItem(new Item.Properties().stacksTo(16)));

  // casts
  // basic
  public static final ItemObject<Item, Item> blankSandCast  = ITEMS.registerTyped("blank_sand_cast", ITEM_PROPS);
  public static final ItemObject<Item, Item> blankRedSandCast  = ITEMS.registerTyped("blank_red_sand_cast", ITEM_PROPS);
  public static final CastItemObject ingotCast  = ITEMS.registerCast("ingot", ITEM_PROPS);
  public static final CastItemObject nuggetCast = ITEMS.registerCast("nugget", ITEM_PROPS);
  public static final CastItemObject gemCast    = ITEMS.registerCast("gem", ITEM_PROPS);
  public static final CastItemObject rodCast    = ITEMS.registerCast("rod", ITEM_PROPS);
  public static final CastItemObject repairKitCast = ITEMS.registerCast(TinkerToolParts.repairKit, ITEM_PROPS);
  // compatability
  public static final CastItemObject plateCast  = ITEMS.registerCast("plate", ITEM_PROPS);
  public static final CastItemObject gearCast   = ITEMS.registerCast("gear", ITEM_PROPS);
  public static final CastItemObject coinCast   = ITEMS.registerCast("coin", ITEM_PROPS);
  public static final CastItemObject wireCast   = ITEMS.registerCast("wire", ITEM_PROPS);
  // small tool heads
  public static final CastItemObject pickHeadCast = ITEMS.registerCast(TinkerToolParts.pickHead, ITEM_PROPS);
  public static final CastItemObject smallAxeHeadCast = ITEMS.registerCast(TinkerToolParts.smallAxeHead, ITEM_PROPS);
  public static final CastItemObject smallBladeCast = ITEMS.registerCast(TinkerToolParts.smallBlade, ITEM_PROPS);
  public static final CastItemObject adzeHeadCast = ITEMS.registerCast(TinkerToolParts.adzeHead, ITEM_PROPS);
  // large tool heads
  public static final CastItemObject hammerHeadCast   = ITEMS.registerCast(TinkerToolParts.hammerHead, ITEM_PROPS);
  public static final CastItemObject broadBladeCast   = ITEMS.registerCast(TinkerToolParts.broadBlade, ITEM_PROPS);
  public static final CastItemObject broadAxeHeadCast = ITEMS.registerCast(TinkerToolParts.broadAxeHead, ITEM_PROPS);
  public static final CastItemObject largePlateCast  = ITEMS.registerCast(TinkerToolParts.largePlate, ITEM_PROPS);
  // bindings
  public static final CastItemObject toolBindingCast = ITEMS.registerCast(TinkerToolParts.toolBinding, ITEM_PROPS);
  public static final CastItemObject toughBindingCast = ITEMS.registerCast(TinkerToolParts.toughBinding, ITEM_PROPS);
  // tool rods
  public static final CastItemObject toolHandleCast  = ITEMS.registerCast(TinkerToolParts.toolHandle, ITEM_PROPS);
  public static final CastItemObject toughHandleCast = ITEMS.registerCast(TinkerToolParts.toughHandle, ITEM_PROPS);
  // bow
  public static final CastItemObject bowLimbCast = ITEMS.registerCast(TinkerToolParts.bowLimb, ITEM_PROPS);
  public static final CastItemObject bowGripCast = ITEMS.registerCast(TinkerToolParts.bowGrip, ITEM_PROPS);
  public static final ItemObject<Item, Item> arrowCast = ITEMS.registerTyped("arrow_cast", TOOLTIP_ITEM);
  // armor
  public static final CastItemObject helmetPlatingCast = ITEMS.registerCast("helmet_plating", () -> new PartCastItem(ITEM_PROPS, () -> TinkerToolParts.plating.get(ArmorItem.Type.HELMET)));
  public static final CastItemObject chestplatePlatingCast = ITEMS.registerCast("chestplate_plating", () -> new PartCastItem(ITEM_PROPS, () -> TinkerToolParts.plating.get(ArmorItem.Type.CHESTPLATE)));
  public static final CastItemObject leggingsPlatingCast = ITEMS.registerCast("leggings_plating", () -> new PartCastItem(ITEM_PROPS, () -> TinkerToolParts.plating.get(ArmorItem.Type.LEGGINGS)));
  public static final CastItemObject bootsPlatingCast = ITEMS.registerCast("boots_plating", () -> new PartCastItem(ITEM_PROPS, () -> TinkerToolParts.plating.get(ArmorItem.Type.BOOTS)));
  public static final CastItemObject mailleCast = ITEMS.registerCast(TinkerToolParts.maille, ITEM_PROPS);
  // dummy cast creation items
  public static final EnumObject<ArmorItem.Type,DummyMaterialItem> dummyPlating = ITEMS.registerEnumTyped(ARMOR_TYPES, "plating_dummy", type -> new DummyMaterialItem(ITEM_PROPS));


  /*
   * Recipe
   */
  // casting
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ItemCastingRecipe>> basinRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ItemCastingRecipe>>register("casting_basin", () -> TinkerRecipeSerializers.of(ItemCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ItemCastingRecipe>> tableRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ItemCastingRecipe>>register("casting_table", () -> TinkerRecipeSerializers.of(ItemCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ContainerFillingRecipe>> basinFillingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ContainerFillingRecipe>>register("basin_filling", () -> TinkerRecipeSerializers.of(ContainerFillingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ContainerFillingRecipe>> tableFillingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ContainerFillingRecipe>>register("table_filling", () -> TinkerRecipeSerializers.of(ContainerFillingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<CastDuplicationRecipe>> basinDuplicationRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<CastDuplicationRecipe>>register("basin_duplication", () -> TinkerRecipeSerializers.of(CastDuplicationRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<CastDuplicationRecipe>> tableDuplicationRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<CastDuplicationRecipe>>register("table_duplication", () -> TinkerRecipeSerializers.of(CastDuplicationRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<PotionCastingRecipe>> basinPotionRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<PotionCastingRecipe>>register("casting_basin_potion", () -> TinkerRecipeSerializers.of(PotionCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<PotionCastingRecipe>> tablePotionRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<PotionCastingRecipe>>register("casting_table_potion", () -> TinkerRecipeSerializers.of(PotionCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<TippingCastingRecipe>> basinTippingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<TippingCastingRecipe>>register("casting_basin_tipping", () -> TinkerRecipeSerializers.of(TippingCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<TippingCastingRecipe>> tableTippingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<TippingCastingRecipe>>register("casting_table_tipping", () -> TinkerRecipeSerializers.of(TippingCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<TipClearingCastingRecipe>> basinTipClearingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<TipClearingCastingRecipe>>register("casting_basin_tipped_clearing", () -> TinkerRecipeSerializers.of(TipClearingCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<TipClearingCastingRecipe>> tableTipClearingRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<TipClearingCastingRecipe>>register("casting_table_tipped_clearing", () -> TinkerRecipeSerializers.of(TipClearingCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<RetexturedCastingRecipe>> retexturedBasinRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<RetexturedCastingRecipe>>register("retextured_casting_basin", () -> TinkerRecipeSerializers.of(RetexturedCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<RetexturedCastingRecipe>> retexturedTableRecipeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<RetexturedCastingRecipe>>register("retextured_casting_table", () -> TinkerRecipeSerializers.of(RetexturedCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  // material casting
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<MaterialCastingRecipe>> basinMaterialSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<MaterialCastingRecipe>>register("basin_casting_material", () -> TinkerRecipeSerializers.of(MaterialCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<MaterialCastingRecipe>> tableMaterialSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<MaterialCastingRecipe>>register("table_casting_material", () -> TinkerRecipeSerializers.of(MaterialCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<CompositeCastingRecipe>> basinCompositeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<CompositeCastingRecipe>>register("basin_casting_composite", () -> TinkerRecipeSerializers.of(CompositeCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<CompositeCastingRecipe>> tableCompositeSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<CompositeCastingRecipe>>register("table_casting_composite", () -> TinkerRecipeSerializers.of(CompositeCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ToolCastingRecipe>> basinToolSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ToolCastingRecipe>>register("basin_tool_casting", () -> TinkerRecipeSerializers.of(ToolCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<ToolCastingRecipe>> tableToolSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<ToolCastingRecipe>>register("table_tool_casting", () -> TinkerRecipeSerializers.of(ToolCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MaterialFluidRecipe>> materialFluidRecipe = RECIPE_SERIALIZERS.register("material_fluid", () -> TinkerLoadableSerializer.of(MaterialFluidRecipe.LOADER));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<PartSwapCastingRecipe>> basinPartSwappingSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<PartSwapCastingRecipe>>register("basin_casting_part_swapping", () -> TinkerRecipeSerializers.of(PartSwapCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<PartSwapCastingRecipe>> tablePartSwappingSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<PartSwapCastingRecipe>>register("table_casting_part_swapping", () -> TinkerRecipeSerializers.of(PartSwapCastingRecipe.LOADER, TinkerRecipeTypes.CASTING_TABLE));
  // molding
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<MoldingRecipe>> moldingBasinSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<MoldingRecipe>>register("molding_basin", () -> TinkerRecipeSerializers.of(MoldingRecipe.LOADER, TinkerRecipeTypes.MOLDING_BASIN));
  public static final DeferredHolder<RecipeSerializer<?>, TypeAwareRecipeSerializer<MoldingRecipe>> moldingTableSerializer = RECIPE_SERIALIZERS.<TypeAwareRecipeSerializer<MoldingRecipe>>register("molding_table", () -> TinkerRecipeSerializers.of(MoldingRecipe.LOADER, TinkerRecipeTypes.MOLDING_TABLE));
  // melting
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MeltingRecipe>> meltingSerializer = RECIPE_SERIALIZERS.register("melting", () -> TinkerLoadableSerializer.of(MeltingRecipe.LOADER));
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<OreMeltingRecipe>> oreMeltingSerializer = RECIPE_SERIALIZERS.register("ore_melting", () -> TinkerLoadableSerializer.of(OreMeltingRecipe.LOADER));
  // TODO 1.21: correct misspelled name
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<DamageableMeltingRecipe>> damagableMeltingSerializer = RECIPE_SERIALIZERS.register("damagable_melting", () -> TinkerLoadableSerializer.of(DamageableMeltingRecipe.LOADER));
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MaterialMeltingRecipe>> materialMeltingSerializer = RECIPE_SERIALIZERS.register("material_melting", () -> TinkerLoadableSerializer.of(MaterialMeltingRecipe.LOADER));
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<MeltingFuel>> fuelSerializer = RECIPE_SERIALIZERS.register("melting_fuel", () -> TinkerLoadableSerializer.of(MeltingFuel.LOADER));
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<EntityMeltingRecipe>> entityMeltingSerializer = RECIPE_SERIALIZERS.register("entity_melting", () -> TinkerLoadableSerializer.of(EntityMeltingRecipe.LOADER));
  // alloying
  public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<AlloyRecipe>> alloyingSerializer = RECIPE_SERIALIZERS.register("alloy", () -> TinkerLoadableSerializer.of(AlloyRecipe.LOADER));

  /*
   * Inventory
   */
  public static final DeferredHolder<MenuType<?>, MenuType<MelterContainerMenu>> melterContainer = MENUS.register("melter", MelterContainerMenu::new);
  public static final DeferredHolder<MenuType<?>, MenuType<HeatingStructureContainerMenu>> smelteryContainer = MENUS.register("smeltery", HeatingStructureContainerMenu::new);
  public static final DeferredHolder<MenuType<?>, MenuType<SingleItemContainerMenu>> singleItemContainer = MENUS.register("single_item", SingleItemContainerMenu::new);
  public static final DeferredHolder<MenuType<?>, MenuType<AlloyerContainerMenu>> alloyerContainer = MENUS.register("alloyer", AlloyerContainerMenu::new);

  @SubscribeEvent
  void commonSetup(FMLCommonSetupEvent event) {
    event.enqueueWork(() -> {
      Consumer<Block> dispenserBehavior = block -> DispenserBlock.registerBehavior(block.asItem(), PlaceBlockDispenserBehavior.INSTANCE);
      searedTank.forEach(dispenserBehavior);
      scorchedTank.forEach(dispenserBehavior);
    });
  }

  @SubscribeEvent
  void gatherData(final GatherDataEvent event) {
    // Runtime-first 1.21 port: providers are migrated separately.
  }

  @SubscribeEvent
  void registerCapabilities(final RegisterCapabilitiesEvent event) {
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, tank.get(), (blockEntity, side) -> blockEntity.getFluidHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, lantern.get(), (blockEntity, side) -> blockEntity.getFluidHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, fluidCannon.get(), (blockEntity, side) -> blockEntity.getFluidHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, fluidCannon.get(), (blockEntity, side) -> blockEntity.getItemHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, castingTank.get(), (blockEntity, side) -> blockEntity.getTank());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, castingTank.get(), (blockEntity, side) -> blockEntity.getItemHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, basin.get(), (blockEntity, side) -> blockEntity.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, table.get(), (blockEntity, side) -> blockEntity.getTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, proxyTank.get(), (blockEntity, side) -> blockEntity.getItemTank());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, proxyTank.get(), (blockEntity, side) -> blockEntity.getItemTank());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, melter.get(), (blockEntity, side) -> blockEntity.getTank());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, melter.get(), (blockEntity, side) -> blockEntity.getItemHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, alloyer.get(), (blockEntity, side) -> blockEntity.getTank());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, smeltery.get(), (blockEntity, side) -> blockEntity.getMeltingInventory());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, foundry.get(), (blockEntity, side) -> blockEntity.getMeltingInventory());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, heater.get(), (blockEntity, side) -> blockEntity.getItemHandler());
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, drain.get(), (blockEntity, side) -> blockEntity.getHandler(side));
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, duct.get(), (blockEntity, side) -> blockEntity.getHandler(side));
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, duct.get(), (blockEntity, side) -> blockEntity.getItemHandler());
    event.registerBlockEntity(Capabilities.ItemHandler.BLOCK, chute.get(), (blockEntity, side) -> blockEntity.getHandler(side));
    event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, channel.get(), (blockEntity, side) -> blockEntity.getFluidHandler(side));

    event.registerItem(Capabilities.FluidHandler.ITEM, (stack, ignored) -> new CopperCanFluidHandler(stack), copperCan);
    searedTank.forEach(item -> event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ignored) -> new TankItemFluidHandler((TankItem)stack.getItem(), stack), item));
    scorchedTank.forEach(item -> event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ignored) -> new TankItemFluidHandler((TankItem)stack.getItem(), stack), item));
    event.registerItem(Capabilities.FluidHandler.ITEM,
      (stack, ignored) -> new TankItemFluidHandler((TankItem)stack.getItem(), stack),
      searedCastingTank, searedFluidCannon, scorchedFluidCannon, endFluidCannon, searedLantern, scorchedLantern);
  }

  /** Adds all relevant items to the creative tab */
  private static void addTabItems(ItemDisplayParameters itemDisplayParameters, Output output) {
    // crafting materials
    output.accept(grout);
    output.accept(searedBrick);
    output.accept(netherGrout);
    output.accept(scorchedBrick);
    output.accept(copperCan);

    // controllers
    output.accept(searedMelter);
    output.accept(searedHeater);
    output.accept(scorchedAlloyer);
    output.accept(smelteryController);
    output.accept(foundryController);

    // IO blocks
    output.accept(searedDrain);
    output.accept(searedDuct);
    output.accept(searedChute);
    output.accept(scorchedDrain);
    output.accept(scorchedDuct);
    output.accept(scorchedChute);

    // tanks
    output.accept(copperGauge);
    output.accept(obsidianGauge);
    accept(output, searedTank);
    // toss in some pre filled fuel tanks
    output.accept(TankItem.fillTank(searedTank, TankType.FUEL_TANK, Fluids.LAVA));
    output.accept(TankItem.fillTank(searedTank, TankType.FUEL_TANK, TinkerFluids.blazingBlood.get()));
    output.accept(searedLantern);
    accept(output, scorchedTank);
    output.accept(TankItem.fillTank(scorchedTank, TankType.FUEL_TANK, Fluids.LAVA));
    output.accept(TankItem.fillTank(scorchedTank, TankType.FUEL_TANK, TinkerFluids.blazingBlood.get()));
    output.accept(scorchedLantern);

    // fluid transfer
    output.accept(searedFaucet);
    output.accept(scorchedFaucet);
    output.accept(searedChannel);
    output.accept(scorchedChannel);
    // casting
    output.accept(searedTable);
    output.accept(scorchedTable);
    output.accept(TinkerCommons.goldBars, TabVisibility.PARENT_TAB_ONLY);
    output.accept(searedBasin);
    output.accept(scorchedBasin);
    output.accept(TinkerCommons.goldPlatform, TabVisibility.PARENT_TAB_ONLY);
    output.accept(searedCastingTank);
    output.accept(scorchedProxyTank);

    // cannons
    output.accept(searedFluidCannon);
    output.accept(scorchedFluidCannon);
    output.accept(endFluidCannon);

    // seared blocks
    accept(output, searedBricks);
    accept(output, searedStone);
    output.accept(searedCrackedBricks);
    output.accept(searedFancyBricks);
    output.accept(searedTriangleBricks);
    accept(output, searedCobble);
    accept(output, searedPaver);
    output.accept(searedLamp);
    output.accept(searedLadder);
    output.accept(searedGlass);
    output.accept(searedTintedGlass);
    output.accept(searedSoulGlass);
    output.accept(searedGlassPane);
    output.accept(searedSoulGlassPane);

    // scorched blocks
    accept(output, scorchedBricks);
    output.accept(chiseledScorchedBricks);
    output.accept(scorchedStone);
    output.accept(polishedScorchedStone);
    accept(output, scorchedRoad);
    output.accept(scorchedLamp);
    output.accept(scorchedLadder);
    output.accept(scorchedGlass);
    output.accept(scorchedTintedGlass);
    output.accept(scorchedSoulGlass);
    output.accept(scorchedGlassPane);
    output.accept(scorchedSoulGlassPane);

    // casts
    addCasts(output, CastItemObject::get);
    output.accept(blankSandCast);
    addCasts(output, CastItemObject::getSand);
    output.accept(blankRedSandCast);
    addCasts(output, CastItemObject::getRedSand);
    // dummy parts are in tool parts creative tab

    // additional texture variants of controllers, drains, and ducts
    Predicate<ItemStack> variant = stack -> {
      output.accept(stack);
      return false;
    };
    RetexturedHelper.addTagVariants(variant, smelteryController, TinkerTags.Items.SEARED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, searedDrain, TinkerTags.Items.SEARED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, searedDuct, TinkerTags.Items.SEARED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, searedChute, TinkerTags.Items.SEARED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, foundryController, TinkerTags.Items.SCORCHED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, scorchedDrain, TinkerTags.Items.SCORCHED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, scorchedDuct, TinkerTags.Items.SCORCHED_BLOCKS);
    RetexturedHelper.addTagVariants(variant, scorchedChute, TinkerTags.Items.SCORCHED_BLOCKS);
  }

  /** Adds adds all casts of the given type to the tab */
  private static void addCasts(CreativeModeTab.Output output, Function<CastItemObject,ItemLike> getter) {
    // common casts
    accept(output, getter, ingotCast);
    accept(output, getter, nuggetCast);
    accept(output, getter, gemCast);
    accept(output, getter, rodCast);
    accept(output, getter, repairKitCast);
    // compat casts
    acceptIfTag(output, getter, plateCast);
    acceptIfTag(output, getter, gearCast);
    acceptIfTag(output, getter, coinCast);
    acceptIfTag(output, getter, wireCast);
    // small heads
    accept(output, getter, pickHeadCast);
    accept(output, getter, smallAxeHeadCast);
    accept(output, getter, smallBladeCast);
    accept(output, getter, adzeHeadCast);
    // large heads
    accept(output, getter, hammerHeadCast);
    accept(output, getter, broadAxeHeadCast);
    accept(output, getter, broadBladeCast);
    accept(output, getter, largePlateCast);
    // binding and rods
    accept(output, getter, toolHandleCast);
    accept(output, getter, toolBindingCast);
    accept(output, getter, toughHandleCast);
    accept(output, getter, toughBindingCast);
    // ranged
    accept(output, getter, bowLimbCast);
    accept(output, getter, bowGripCast);
    output.accept(arrowCast);
    // no binding cast
    // armor
    accept(output, getter, helmetPlatingCast);
    accept(output, getter, chestplatePlatingCast);
    accept(output, getter, leggingsPlatingCast);
    accept(output, getter, bootsPlatingCast);
    accept(output, getter, mailleCast);
  }

  /** Adds a cast to the tab */
  private static void accept(CreativeModeTab.Output output, Function<CastItemObject,ItemLike> getter, CastItemObject cast) {
    output.accept(getter.apply(cast));
  }

  /** Adds a cast to the tab */
  private static void acceptIfTag(CreativeModeTab.Output output, Function<CastItemObject,ItemLike> getter, CastItemObject cast) {
    acceptIfTag(output, getter.apply(cast), ItemTags.create(commonResource(cast.getName().getPath() + "s")));
  }


  // properties

  /** Properties for smeltery or foundry blocks. */
  private static Properties structureProps(MapColor color, SoundType sound) {
    return builder(color, sound).instrument(NoteBlockInstrument.BASEDRUM).requiresCorrectToolForDrops().isValidSpawn(SearedBlock.VALID_SPAWN);
  }

  /** Properties for transparent smeltery or foundry blocks, such as glass. */
  private static Properties structureNonSolid(MapColor color, SoundType sound) {
    return structureProps(color, sound).isValidSpawn(Blocks::never).isRedstoneConductor(NEVER).isSuffocating(NEVER).isViewBlocking(NEVER).noOcclusion().forceSolidOn();
  }

  /** Properties for an opaque seared block, such as bricks. */
  private static Properties searedSolidProps(int factor) {
    return structureProps(MapColor.COLOR_GRAY, SoundType.METAL).strength(3.0F * factor, 9.0F * factor);
  }

  /** Properties for a transparent seared block, such as glass. */
  private static Properties searedNonSolidProps(SoundType sound) {
    return structureNonSolid(MapColor.COLOR_GRAY, sound).strength(3.0F, 9.0F);
  }

  /** Properties for an opaque seared block, such as bricks. */
  private static Properties scorchedSolidProps(int factor) {
    return structureProps(MapColor.TERRACOTTA_BROWN, SoundType.BASALT).strength(2.5F * factor, 8.0F * factor);
  }

  /** Properties for a transparent seared block, such as glass. */
  private static Properties scorchedNonSolidProps(SoundType sound) {
    return structureNonSolid(MapColor.TERRACOTTA_BROWN, sound).strength(2.5F, 8.0F);
  }
}
