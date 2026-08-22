package com.plinh.baitap.network;

import com.plinh.baitap.Baitap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public class ModMessages {
    private static SimpleChannel INSTANCE;
    private static int packetId = 0;

    private static int id() {
        return packetId++;
    }

    public static void register() {
        ResourceLocation cnn = ResourceLocation.tryParse(Baitap.MOD_ID + ":messages");
        INSTANCE = NetworkRegistry.newSimpleChannel(
                cnn,
                () -> "1.0",
                "1.0"::equals,
                "1.0"::equals
        );

        // Đăng ký C2SSortPacket (Client -> Server)
        INSTANCE.messageBuilder(C2SSortPacket.class, id(), NetworkDirection.PLAY_TO_SERVER)
                .decoder(C2SSortPacket::new)
                .encoder(C2SSortPacket::toBytes)
                .consumer(C2SSortPacket::handle)
                .add();
    }
    // Hàm tiện ích để gửi Packet từ Client lên Server
    public static void sendToServer(Object message) {
        INSTANCE.sendToServer(message);
    }
}