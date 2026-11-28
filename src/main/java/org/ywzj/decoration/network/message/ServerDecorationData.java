package org.ywzj.decoration.network.message;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.ywzj.decoration.custom.DecorationData;
import org.ywzj.decoration.custom.Decorations;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.codec.StreamCodec;
import org.ywzj.decoration.YwzjDecoration;

public class ServerDecorationData implements CustomPacketPayload {

    public static final Type<ServerDecorationData> TYPE = new Type<>(YwzjDecoration.modLocation("decoration_data"));
    public static final StreamCodec<FriendlyByteBuf, ServerDecorationData> CODEC = StreamCodec.ofMember(ServerDecorationData::encode, ServerDecorationData::decode);

    @Override
    public Type<ServerDecorationData> type() {
        return TYPE;
    }


    public Map<ResourceLocation, DecorationData> data = Map.of();

    public ServerDecorationData() {}

    public ServerDecorationData(Map<ResourceLocation, DecorationData> data) {
        this.data = data;
    }

    public static ServerDecorationData decode(FriendlyByteBuf buf) {
        ServerDecorationData message = new ServerDecorationData();
        message.data = buf.readMap(HashMap::new, FriendlyByteBuf::readResourceLocation, ServerDecorationData::readDecorationData);
        return message;
    }

    private static DecorationData readDecorationData(FriendlyByteBuf buf) {
        DecorationData data = new DecorationData();
        data.setWidth(buf.readFloat());
        data.setLength(buf.readFloat());
        data.setHeight(buf.readFloat());
        return data;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeMap(data, FriendlyByteBuf::writeResourceLocation, (buffer, decorationData) -> {
            buffer.writeFloat(decorationData.getWidth());
            buffer.writeFloat(decorationData.getLength());
            buffer.writeFloat(decorationData.getHeight());
        });
    }

    public static void onServerMessageReceived(ServerDecorationData message, IPayloadContext context) {
        context.enqueueWork(() -> Decorations.setClientData(message.data));
    }

}
