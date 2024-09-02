package insane96mcp.insanelib.network.payload;

import insane96mcp.insanelib.InsaneLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.Utf8String;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record JsonConfigSync(ResourceLocation jsonConfigSync, String json, int jsonSize) implements CustomPacketPayload {

    static StreamCodec<ByteBuf, String> STRING_UTF8 = new StreamCodec<>() {
        public String decode(ByteBuf byteBuf) {
            return Utf8String.read(byteBuf, 1048576);
        }

        public void encode(ByteBuf byteBuf, String s) {
            Utf8String.write(byteBuf, s, 1048576);
        }
    };

    public static final CustomPacketPayload.Type<JsonConfigSync> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(InsaneLib.MOD_ID, "json_config_sync"));
    public static final StreamCodec<ByteBuf, JsonConfigSync> STREAM_CODEC = net.minecraft.network.codec.StreamCodec.composite(
            ResourceLocation.STREAM_CODEC,
            JsonConfigSync::jsonConfigSync,
            STRING_UTF8,
            JsonConfigSync::json,
            JsonConfigSync::new
    );

    public JsonConfigSync(ResourceLocation jsonConfigSync, String json) {
        this(jsonConfigSync, json, json.length());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
