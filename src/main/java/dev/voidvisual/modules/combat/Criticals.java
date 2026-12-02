package dev.voidvisual.modules.combat;

import dev.voidvisual.core.Category;
import dev.voidvisual.core.Events;
import dev.voidvisual.core.Module;
import dev.voidvisual.setting.ModeSetting;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;

public final class Criticals extends Module {
    private final ModeSetting mode = add(new ModeSetting("Mode", "Packet", "Packet", "MiniJump"));

    public Criticals() {
        super("Criticals", "Sends position packets so ground attacks land as critical hits.", Category.COMBAT);
        listen(Events.Attack.class, e -> {
            ClientPlayerEntity p = mc.player;
            ClientPlayNetworkHandler h = mc.getNetworkHandler();
            if (p == null || h == null || !(e.target instanceof LivingEntity) || !canCrit(p)) return;
            double x = p.getX(), y = p.getY(), z = p.getZ();
            if (mode.index == 0) {
                send(h, x, y + 0.0625, z);
                send(h, x, y, z);
            } else {
                send(h, x, y + 0.11, z);
                send(h, x, y + 0.1100013579, z);
                send(h, x, y + 0.0000013579, z);
            }
        });
    }

    public boolean canCrit(PlayerEntity p) {
        return p.isOnGround() && !p.isTouchingWater() && !p.isInLava() && !p.isClimbing() && !p.hasVehicle();
    }

    private static void send(ClientPlayNetworkHandler h, double x, double y, double z) {
        h.sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, false));
    }
}
