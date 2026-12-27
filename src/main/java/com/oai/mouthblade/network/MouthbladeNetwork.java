package com.oai.mouthblade.network;

import com.oai.mouthblade.MouthbladeMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class MouthbladeNetwork {
    private static final String PROTOCOL = "2";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(MouthbladeMod.MODID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private static boolean registered = false;

    private MouthbladeNetwork() {}

    public static void register() {
        if (registered) return;
        registered = true;
        CHANNEL.registerMessage(0, ChatMessagePacket.class,
                ChatMessagePacket::encode, ChatMessagePacket::decode, ChatMessagePacket::handle);
        CHANNEL.registerMessage(1, WheelActionPacket.class,
                WheelActionPacket::encode, WheelActionPacket::decode, WheelActionPacket::handle);
    }
}
