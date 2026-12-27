package com.oai.mouthblade.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.oai.mouthblade.MouthbladeMod;
import com.oai.mouthblade.client.screen.MouthbladeWheelScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = MouthbladeMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class MouthbladeClient {
    public static final KeyMapping OPEN_WHEEL = new KeyMapping(
            "key.mouthblade.open_wheel", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V,
            "key.categories.mouthblade");

    private MouthbladeClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_WHEEL);
    }

    @Mod.EventBusSubscriber(modid = MouthbladeMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static class ClientEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft minecraft = Minecraft.getInstance();
            if (!OPEN_WHEEL.consumeClick() || minecraft.player == null || minecraft.screen != null) return;
            boolean hasMouthblade = minecraft.player.getMainHandItem().is(MouthbladeMod.MOUTHBLADE.get())
                    || minecraft.player.getOffhandItem().is(MouthbladeMod.MOUTHBLADE.get());
            if (hasMouthblade) minecraft.setScreen(new MouthbladeWheelScreen());
        }
    }
}
