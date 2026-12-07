package slimeknights.tconstruct.compat.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Optional;

/** Compatibility helper for the removed Mantle BlockEntityHelper#get. */
public final class TinkerBlockEntityHelper {
  /** Gets the block entity at the position if it matches the given class. */
  public static <T> Optional<T> get(Class<T> clazz, BlockGetter level, BlockPos pos) {
    Object be = level.getBlockEntity(pos);
    return clazz.isInstance(be) ? Optional.of(clazz.cast(be)) : Optional.empty();
  }

  private TinkerBlockEntityHelper() {}
}
