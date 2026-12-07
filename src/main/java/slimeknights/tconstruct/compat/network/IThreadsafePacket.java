package slimeknights.tconstruct.compat.network;

import java.util.function.Supplier;

/**
 * Packet instance that automatically wraps the logic in {@link PacketContext#enqueueWork(Runnable)} for thread safety.
 */
public interface IThreadsafePacket extends ISimplePacket {
  @Override
  default void handle(Supplier<PacketContext> supplier) {
    PacketContext context = supplier.get();
    context.enqueueWork(() -> handleThreadsafe(context));
    context.setPacketHandled(true);
  }

  /**
   * Handles receiving the packet on the correct thread.
   * @param context  Packet context
   */
  void handleThreadsafe(PacketContext context);
}
