package com.oai.mouthblade.network;

import com.oai.mouthblade.MouthbladeMod;
import com.oai.mouthblade.item.MouthbladeItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkEvent;

import java.util.Comparator;
import java.util.function.Supplier;

public class WheelActionPacket {
    private static final String COOLDOWN = "mouthblade_wheel_cooldown";
    private static final String AUTO_DISABLED = "mouthblade_offhand_auto_disabled";
    private final int action;

    public WheelActionPacket(int action) { this.action = Math.max(0, Math.min(7, action)); }
    public static void encode(WheelActionPacket packet, FriendlyByteBuf buffer) { buffer.writeVarInt(packet.action); }
    public static WheelActionPacket decode(FriendlyByteBuf buffer) { return new WheelActionPacket(buffer.readVarInt()); }

    public static void handle(WheelActionPacket packet, Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            boolean hasMouthblade = MouthbladeItem.isMouthblade(player.getMainHandItem())
                    || MouthbladeItem.isMouthblade(player.getOffhandItem());
            if (!hasMouthblade) return;

            var data = player.getPersistentData();
            if (packet.action != 7 && data.getInt(COOLDOWN) > 0) {
                player.displayClientMessage(Component.literal("「万象」：战术模块还在冷却，稍等一下。").withStyle(ChatFormatting.GRAY), true);
                return;
            }
            switch (packet.action) {
                case 0 -> {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1));
                    player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 240, 1));
                    say(player, "护盾展开！这次可别站着吃伤害。"); data.putInt(COOLDOWN, 240);
                }
                case 1 -> {
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 180, 0));
                    player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 180, 1));
                    say(player, "追猎协议启动。看准了再砍，别挥空。"); data.putInt(COOLDOWN, 300);
                }
                case 2 -> {
                    player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 160, 1));
                    say(player, "生命维持系统启动。趁现在喘口气。"); data.putInt(COOLDOWN, 360);
                }
                case 3 -> {
                    player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1200, 0));
                    say(player, "照明辅助已启动。黑暗现在归我管。"); data.putInt(COOLDOWN, 100);
                }
                case 4 -> {
                    LivingEntity target = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(24.0D),
                                    e -> e.isAlive() && e != player && e instanceof Enemy)
                            .stream().min(Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
                    if (target == null) say(player, "扫描完成：附近没有可标记的敌对目标。");
                    else { target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0)); say(player, "目标已标记。就是它，别砍错了。"); }
                    data.putInt(COOLDOWN, 100);
                }
                case 5 -> {
                    var targets = player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(4.0D),
                            e -> e.isAlive() && e != player && e instanceof Enemy);
                    for (LivingEntity target : targets) {
                        target.hurt(player.damageSources().playerAttack(player), 5.0F);
                        target.knockback(0.85D, player.getX() - target.getX(), player.getZ() - target.getZ());
                    }
                    say(player, targets.isEmpty() ? "周围很安全，震荡波取消。" : "震荡波释放！清出一点空间。");
                    data.putInt(COOLDOWN, 260);
                }
                case 6 -> {
                    boolean moved = retreat(player);
                    say(player, moved ? "撤离成功！先拉开距离，剩下的交给我。" : "周围空间太挤，找不到安全落点！");
                    data.putInt(COOLDOWN, 220);
                }
                case 7 -> {
                    boolean disabled = !data.getBoolean(AUTO_DISABLED);
                    data.putBoolean(AUTO_DISABLED, disabled);
                    say(player, disabled ? "副手自动攻击已暂停。需要时再叫我。" : "副手自动攻击已恢复。敌人，排好队。");
                }
                default -> { }
            }
        });
        context.setPacketHandled(true);
    }

    private static boolean retreat(ServerPlayer player) {
        Vec3 look = player.getLookAngle();
        Vec3 backward = new Vec3(-look.x, 0.0D, -look.z);
        if (backward.lengthSqr() < 1.0E-5D) {
            float yaw = player.getYRot() * ((float)Math.PI / 180F);
            backward = new Vec3(Math.sin(yaw), 0.0D, -Math.cos(yaw));
        }
        backward = backward.normalize();
        BlockPos origin = player.blockPosition();

        for (int distance = 4; distance >= 1; distance--) {
            for (int side = 0; side <= 2; side++) {
                for (int vertical = 1; vertical >= -1; vertical--) {
                    double sideOffset = side == 0 ? 0.0D : (side == 1 ? 0.65D : -0.65D);
                    Vec3 right = new Vec3(-backward.z, 0.0D, backward.x);
                    Vec3 horizontal = backward.scale(distance).add(right.scale(sideOffset));
                    BlockPos feet = BlockPos.containing(player.getX() + horizontal.x, origin.getY() + vertical, player.getZ() + horizontal.z);
                    BlockPos below = feet.below();
                    if (!player.level().getBlockState(below).isFaceSturdy(player.level(), below, net.minecraft.core.Direction.UP)) continue;
                    if (!player.level().getBlockState(feet).getCollisionShape(player.level(), feet).isEmpty()) continue;
                    if (!player.level().getBlockState(feet.above()).getCollisionShape(player.level(), feet.above()).isEmpty()) continue;

                    double targetY = feet.getY();
                    Vec3 destination = new Vec3(feet.getX() + 0.5D, targetY, feet.getZ() + 0.5D);
                    AABB movedBox = player.getBoundingBox().move(destination.subtract(player.position()));
                    if (!player.level().noCollision(player, movedBox)) continue;
                    player.teleportTo(destination.x, destination.y, destination.z);
                    player.fallDistance = 0.0F;
                    return true;
                }
            }
        }
        return false;
    }

    private static void say(ServerPlayer player, String message) {
        player.displayClientMessage(Component.literal("「万象」：" + message).withStyle(ChatFormatting.LIGHT_PURPLE), false);
    }
    public static boolean isAutoAttackDisabled(ServerPlayer player) {
        return player.getPersistentData().getBoolean(AUTO_DISABLED);
    }
    public static void tickCooldown(ServerPlayer player) {
        var data = player.getPersistentData();
        int value = data.getInt(COOLDOWN);
        if (value > 0) data.putInt(COOLDOWN, value - 1);
    }
}
