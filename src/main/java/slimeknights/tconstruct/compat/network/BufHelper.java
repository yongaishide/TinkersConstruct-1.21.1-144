package slimeknights.tconstruct.compat.network;

import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

/** Helpers for the 1.20 era packet code that predates registry aware buffers. */
public final class BufHelper {
  /**
   * Casts a packet buffer to the registry aware buffer NeoForge passes at runtime.
   * Legacy tests and a few code paths still create plain buffers; wrap those so the
   * loadable stream codecs can still write to the same underlying buffer.
   */
  public static RegistryFriendlyByteBuf registry(FriendlyByteBuf buf) {
    if (buf instanceof RegistryFriendlyByteBuf registryBuf) {
      return registryBuf;
    }
    return new RegistryFriendlyByteBuf(buf, RegistryAccess.EMPTY);
  }

  private BufHelper() {}
}
