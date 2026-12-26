package com.oai.mouthblade.network;

import com.oai.mouthblade.dialogue.MouthbladeDialogue;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public class ChatMessagePacket {
    private final String message;

    public ChatMessagePacket(String message) {
        this.message = message == null ? "" : message.substring(0, Math.min(message.length(), 256));
    }

    public static void encode(ChatMessagePacket packet, FriendlyByteBuf buffer) {
        buffer.writeUtf(packet.message, 256);
    }

    public static ChatMessagePacket decode(FriendlyByteBuf buffer) {
        return new ChatMessagePacket(buffer.readUtf(256));
    }

    public static void handle(ChatMessagePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) MouthbladeDialogue.reply(player, packet.message);
        });
        context.setPacketHandled(true);
    }
}