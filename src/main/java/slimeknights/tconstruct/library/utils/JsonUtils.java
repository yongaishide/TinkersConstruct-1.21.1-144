package slimeknights.tconstruct.library.utils;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import slimeknights.tconstruct.common.network.TinkerNetwork;
import slimeknights.tconstruct.compat.network.ISimplePacket;

import java.util.ArrayList;
import java.util.List;


/** Helpers for a few JSON related tasks */
public class JsonUtils {
  private JsonUtils() {}

  /** Called when the player logs in to send packets */
  public static void syncPackets(OnDatapackSyncEvent event, ISimplePacket... packets) {
    List<ServerPlayer> players = new ArrayList<>();
    ServerPlayer single = event.getPlayer();
    if (single != null) {
      players.add(single);
    } else {
      players.addAll(event.getPlayerList().getPlayers());
    }
    TinkerNetwork network = TinkerNetwork.getInstance();
    for (ServerPlayer player : players) {
      // the integrated server's client shares the static registries with the server, sending would recreate them a second time
      if (player.connection.getConnection().isMemoryConnection()) {
        continue;
      }
      for (ISimplePacket packet : packets) {
        network.sendTo(packet, player);
      }
    }
  }

  /** Creates a JSON object with the given key set to a resource location */
  public static JsonObject withLocation(String key, ResourceLocation value) {
    JsonObject json = new JsonObject();
    json.addProperty(key, value.toString());
    return json;
  }

  /** Creates a JSON object with the given type set, makes using {@link slimeknights.mantle.data.gson.GenericRegisteredSerializer} easier */
  public static JsonObject withType(ResourceLocation type) {
    return withLocation("type", type);
  }
}
