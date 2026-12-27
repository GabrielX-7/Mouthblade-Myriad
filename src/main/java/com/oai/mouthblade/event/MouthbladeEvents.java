package com.oai.mouthblade.event;

import com.oai.mouthblade.MouthbladeMod;
import com.oai.mouthblade.item.MouthbladeItem;
import com.oai.mouthblade.network.WheelActionPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = MouthbladeMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MouthbladeEvents {
    private static final String TICKS = "mouthblade_idle_ticks";
    private static final String OFFHAND_COOLDOWN = "mouthblade_offhand_cooldown";
    private static final String OFFHAND_STATUS = "mouthblade_offhand_status";

    private MouthbladeEvents() {}

    @SubscribeEvent
    public static void onItemCrafted(net.minecraftforge.event.entity.player.PlayerEvent.ItemCraftedEvent event) {
        ItemStack result = event.getCrafting();
        if (!(result.getItem() instanceof MouthbladeItem crafted)) return;
        int targetTier = crafted.getMaterialTier();
        if (targetTier <= 1) return;
        // Preserve bond XP, kill count, chatter state, custom name and any future stored
        // creature-echo data when upgrading through the crafting table.
        for (int slot = 0; slot < event.getInventory().getContainerSize(); slot++) {
            ItemStack ingredient = event.getInventory().getItem(slot);
            if (ingredient.getItem() instanceof MouthbladeItem source
                    && source.getMaterialTier() == targetTier - 1) {
                if (ingredient.hasTag()) result.setTag(ingredient.getTag().copy());
                break;
            }
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof Player player) || player.level().isClientSide) return;
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof MouthbladeItem)) stack = player.getOffhandItem();
        if (!(stack.getItem() instanceof MouthbladeItem)) return;

        int kills = MouthbladeItem.getKills(stack) + 1;
        stack.getOrCreateTag().putInt("MouthbladeKills", kills);
        MouthbladeItem.grantBondXp(stack, player, 18);
        if (kills % 5 == 0) {
            player.displayClientMessage(Component.literal("「万象」：第 " + kills + " 个了！我开始怀疑你是不是在刷 KPI。")
                    .withStyle(ChatFormatting.LIGHT_PURPLE), false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide) return;
        Player player = event.player;
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            WheelActionPacket.tickCooldown(serverPlayer);
        }
        ItemStack offhand = player.getOffhandItem();

        if (offhand.getItem() instanceof MouthbladeItem && !player.isSpectator()
                && !(player instanceof net.minecraft.server.level.ServerPlayer sp && WheelActionPacket.isAutoAttackDisabled(sp))) {
            int statusTicks = player.getPersistentData().getInt(OFFHAND_STATUS) + 1;
            if (statusTicks >= 100) {
                player.getPersistentData().putInt(OFFHAND_STATUS, 0);
                player.displayClientMessage(Component.literal("「万象」：副手自动战斗在线，正在扫描 8 格内目标。")
                        .withStyle(ChatFormatting.AQUA), true);
            } else {
                player.getPersistentData().putInt(OFFHAND_STATUS, statusTicks);
            }

            int cooldown = player.getPersistentData().getInt(OFFHAND_COOLDOWN);
            if (cooldown > 0) {
                player.getPersistentData().putInt(OFFHAND_COOLDOWN, cooldown - 1);
            } else {
                AABB searchBox = player.getBoundingBox().inflate(8.0D);
                LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class, searchBox,
                                entity -> entity.isAlive() && entity != player && entity instanceof Enemy
                                        && entity.distanceToSqr(player) <= 64.0D)
                        .stream().min((a, b) -> Double.compare(a.distanceToSqr(player), b.distanceToSqr(player)))
                        .orElse(null);
                if (target != null) {
                    float damage = Math.min(10.0F, 4.0F + (MouthbladeItem.getMaterialTier(offhand) - 1) * 0.65F);
                    boolean hit = target.hurt(player.damageSources().playerAttack(player), damage);
                    if (hit) {
                        player.getPersistentData().putInt(OFFHAND_COOLDOWN, 20);
                        target.knockback(0.35D, player.getX() - target.getX(), player.getZ() - target.getZ());
                        player.swing(InteractionHand.OFF_HAND, true);
                        offhand.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(InteractionHand.OFF_HAND));
                        player.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                                SoundSource.PLAYERS, 0.75F, 1.1F + player.getRandom().nextFloat() * 0.2F);
                    }
                }
            }
        } else {
            player.getPersistentData().putInt(OFFHAND_COOLDOWN, 0);
            player.getPersistentData().putInt(OFFHAND_STATUS, 0);
        }

        ItemStack mainhand = player.getMainHandItem();
        if (!(mainhand.getItem() instanceof MouthbladeItem)) {
            player.getPersistentData().putInt(TICKS, 0);
            return;
        }
        int ticks = player.getPersistentData().getInt(TICKS) + 1;
        player.getPersistentData().putInt(TICKS, ticks);
        if (ticks >= 900) {
            player.getPersistentData().putInt(TICKS, 0);
            if (player.getRandom().nextInt(5) == 0) {
                String[] lines = {
                        "你已经盯着这个方块看了半天。它不会自己变成钻石的。",
                        "我刚做了个梦，梦见自己是一把勺子。比现在有前途。",
                        "你要不要休息一下？我不是关心你，我只是怕你手滑把我扔了。",
                        "前面有怪。别紧张，我也没准备好。",
                        "你背包里那堆泥土……是有收藏癖吗？"
                };
                player.displayClientMessage(Component.literal("「万象」：" + lines[player.getRandom().nextInt(lines.length)])
                        .withStyle(ChatFormatting.LIGHT_PURPLE), false);
            }
        }
    }
}
