package com.example.examplemod;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public class StormNetwork {
    private static final String PROTOCOL_VERSION = "1";
    public static final SimpleChannel INSTANCE = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Desertpunk.MODID, "main"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals
    );

    public static void register() {
        INSTANCE.registerMessage(0, SyncStormPacket.class, SyncStormPacket::encode, SyncStormPacket::new, SyncStormPacket::handle);
    }

    // --- THE PACKET ---
    public static class SyncStormPacket {
        public final double x, z;

        public SyncStormPacket(double x, double z) {
            this.x = x;
            this.z = z;
        }

        public SyncStormPacket(FriendlyByteBuf buffer) {
            this.x = buffer.readDouble();
            this.z = buffer.readDouble();
        }

        public void encode(FriendlyByteBuf buffer) {
            buffer.writeDouble(this.x);
            buffer.writeDouble(this.z);
        }

        public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
            NetworkEvent.Context context = contextSupplier.get();
            context.enqueueWork(() -> {
                // Safely update client-side data variables
                ClientStormData.update(x, z);
            });
            context.setPacketHandled(true);
        }
    }
}