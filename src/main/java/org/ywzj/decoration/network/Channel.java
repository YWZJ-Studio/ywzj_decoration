package org.ywzj.decoration.network;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.ywzj.decoration.YwzjDecoration;
import org.ywzj.decoration.network.message.ClientDecorationAction;
import org.ywzj.decoration.network.message.ClientSewingAction;
import org.ywzj.decoration.network.message.ServerDecorationData;

public class Channel {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar(YwzjDecoration.PROTOCOL);
        registrar.playToServer(ClientDecorationAction.TYPE, ClientDecorationAction.CODEC, ClientDecorationAction::onClientMessageReceived);
        registrar.playToClient(ServerDecorationData.TYPE, ServerDecorationData.CODEC, ServerDecorationData::onServerMessageReceived);
        registrar.playToServer(ClientSewingAction.TYPE, ClientSewingAction.CODEC, ClientSewingAction::handle);
    }
}
