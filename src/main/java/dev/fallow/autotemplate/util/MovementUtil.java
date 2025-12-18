package dev.fallow.autotemplate.util;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.UpdatePlayerAbilitiesC2SPacket;
import net.minecraft.util.math.Vec3d;

/**
 * Utility class for handling player movement operations.
 */
public class MovementUtil {
    /**
     * Moves the player to the specified position and syncs with the server.
     * Sets velocity to zero to prevent drift.
     */
    public static void teleportTo(ClientPlayerEntity player, Vec3d position) {
        player.setPosition(position.x, position.y, position.z);
        player.setVelocity(Vec3d.ZERO);
        player.networkHandler.sendPacket(new PlayerMoveC2SPacket.Full(
                position.x, position.y, position.z,
                player.getYaw(), player.getPitch(),
                true, false
        ));
    }

    /**
     * Ensures the player is in flying mode and syncs with the server.
     */
    public static void ensureFlying(ClientPlayerEntity player) {
        if (!player.getAbilities().flying) {
            player.getAbilities().flying = true;
            player.networkHandler.sendPacket(new UpdatePlayerAbilitiesC2SPacket(player.getAbilities()));
        }
    }

    /**
     * Calculates a position moved toward a target by at most maxDistance.
     */
    public static Vec3d moveToward(Vec3d current, Vec3d target, double maxDistance) {
        Vec3d direction = target.subtract(current);
        double distance = direction.length();

        if (distance <= maxDistance) {
            return target;
        }

        return current.add(direction.normalize().multiply(maxDistance));
    }

    /**
     * Calculates horizontal distance (ignoring Y) between two positions.
     */
    public static double horizontalDistance(Vec3d a, Vec3d b) {
        double dx = b.x - a.x;
        double dz = b.z - a.z;
        return Math.sqrt(dx * dx + dz * dz);
    }
}
