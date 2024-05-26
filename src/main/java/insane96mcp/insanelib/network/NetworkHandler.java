package insane96mcp.insanelib.network;

import insane96mcp.insanelib.network.payload.CreeperDataSync;
import insane96mcp.insanelib.network.payload.JsonConfigSync;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(bus = EventBusSubscriber.Bus.MOD)
public class NetworkHandler {
    private static final String PROTOCOL_VERSION = Integer.toString(1);

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(PROTOCOL_VERSION);
        registrar.playToClient(
                CreeperDataSync.TYPE,
                CreeperDataSync.STREAM_CODEC,
                ClientNetworkHandler::handleCreeperDataSync
        );
        registrar.playToClient(
                JsonConfigSync.TYPE,
                JsonConfigSync.STREAM_CODEC,
                ClientNetworkHandler::handleJsonConfigSync
        );
    }
}
