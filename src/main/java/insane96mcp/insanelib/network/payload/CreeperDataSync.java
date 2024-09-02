package insane96mcp.insanelib.network.payload;

import insane96mcp.insanelib.InsaneLib;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record CreeperDataSync(int id, short fuse, byte explosionRadius) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<CreeperDataSync> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(InsaneLib.MOD_ID, "creeper_data_sync"));
    public static final StreamCodec<ByteBuf, CreeperDataSync> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            CreeperDataSync::id,
            ByteBufCodecs.SHORT,
            CreeperDataSync::fuse,
            ByteBufCodecs.BYTE,
            CreeperDataSync::explosionRadius,
            CreeperDataSync::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /*public static void encode(MessageCreeperDataSync pkt, FriendlyByteBuf buf) {
        buf.writeInt(pkt.id);
        buf.writeShort(pkt.fuse);
        buf.writeByte(pkt.explosionRadius);
    }

    public static MessageCreeperDataSync decode(FriendlyByteBuf buf) {
        return new MessageCreeperDataSync(buf.readInt(), buf.readShort(), buf.readByte());
    }

    public static void handle(final MessageCreeperDataSync message, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> ClientNetworkHandler.handleCreeperDataSyncMessage(message.id, message.fuse, message.explosionRadius));
        ctx.get().setPacketHandled(true);
    }

    public static void syncCreeperToPlayers(Creeper creeper) {
        CompoundTag compound = new CompoundTag();
        creeper.addAdditionalSaveData(compound);

        Object msg = new MessageCreeperDataSync(creeper.getId(), compound.getShort("Fuse"), compound.getByte("ExplosionRadius"));
        for (Player player : creeper.level().players()) {
            NetworkHandler.CHANNEL.sendTo(msg, ((ServerPlayer) player).connection.connection, NetworkDirection.PLAY_TO_CLIENT);
        }
    }*/
}
