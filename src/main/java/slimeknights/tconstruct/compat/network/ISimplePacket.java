package slimeknights.tconstruct.compat.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Supplier;

/**
 * Packet interface to add common methods for registration.
 * Compatibility copy of Mantle's 1.20-era packet contract.
 */
public interface ISimplePacket {
  /**
   * Encodes a packet for the buffer
   * @param buf  Buffer instance
   */
  void encode(FriendlyByteBuf buf);

  /**
   * Handles receiving the packet
   * @param context  Packet context
   */
  void handle(Supplier<PacketContext> context);
}
