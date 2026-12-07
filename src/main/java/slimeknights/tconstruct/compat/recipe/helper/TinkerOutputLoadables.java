package slimeknights.tconstruct.compat.recipe.helper;

import slimeknights.mantle.data.loadable.common.CodecStreamable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.recipe.helper.FluidOutput;
import slimeknights.mantle.recipe.helper.ItemOutput;

/**
 * Output loadables with permissive network codecs.
 *
 * <p>NeoForge 1.21's required item/fluid stack stream codecs reject empty stacks. Recipe outputs
 * may resolve empty when their tag is missing, which used to round trip fine; keep that behaviour
 * on the network while still requiring the fields in JSON.
 */
public final class TinkerOutputLoadables {
  /** Required stack in JSON, optional on the network. */
  public static final RecordLoadable<ItemOutput> REQUIRED_STACK = ItemOutput.REQUIRED_STACK_LOADABLE.withNetwork(new CodecStreamable<>(ItemOutput.OPTIONAL_STREAM_CODEC));
  /** Required item in JSON, optional on the network. */
  public static final RecordLoadable<ItemOutput> REQUIRED_ITEM = ItemOutput.REQUIRED_ITEM_LOADABLE.withNetwork(new CodecStreamable<>(ItemOutput.OPTIONAL_STREAM_CODEC));
  /** Required fluid in JSON, optional on the network. */
  public static final RecordLoadable<FluidOutput> REQUIRED_FLUID = FluidOutput.REQUIRED_LOADABLE.withNetwork(new CodecStreamable<>(FluidOutput.OPTIONAL_STREAM_CODEC));

  private TinkerOutputLoadables() {}
}
