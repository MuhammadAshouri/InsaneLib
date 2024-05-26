package insane96mcp.insanelib.network;

import insane96mcp.insanelib.base.JsonFeature;
import insane96mcp.insanelib.network.payload.CreeperDataSync;
import insane96mcp.insanelib.network.payload.JsonConfigSync;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class ClientNetworkHandler {
    public static void handleCreeperDataSync(final CreeperDataSync data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = Minecraft.getInstance().level;
            //noinspection ConstantConditions
            Entity entity = level.getEntity(data.id());
            if (entity instanceof Creeper creeper) {
                CompoundTag nbt = new CompoundTag();
                creeper.addAdditionalSaveData(nbt);
                nbt.putShort("Fuse", data.fuse());
                nbt.putShort("ExplosionRadius", data.explosionRadius());
                creeper.readAdditionalSaveData(nbt);
            }
        })
        .exceptionally(e -> {
            context.disconnect(Component.translatable("insanelib.networking.failed", e.getMessage()));
            return null;
        });
    }
    public static void handleJsonConfigSync(final JsonConfigSync message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            JsonFeature.SyncType syncType = JsonFeature.getSyncType(message.jsonConfigSync());
            if (syncType == null)
                throw new NullPointerException("Failed to get JsonConfigSync with id %s".formatted(message.jsonConfigSync()));
            syncType.onSync.accept(message.json());
        })
        .exceptionally(e -> {
            context.disconnect(Component.translatable("insanelib.networking.failed", e.getMessage()));
            return null;
        });
    }
}
