package dev.sprintbridge.client;

import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.collection.ReusableStream;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.World;

/** Stand-ins for entity and math methods that Minecraft 1.16.5 does not have. */
final class Compat {
    private Compat() {}

    static Vec3d eye(ClientPlayerEntity p) { return new Vec3d(p.getX(), p.getEyeY(), p.getZ()); }
    static double reach(ClientPlayerEntity p) { return MinecraftClient.getInstance().interactionManager.getReachDistance(); }
    static double horizontal(Vec3d v) { return Math.sqrt(v.x * v.x + v.z * v.z); }
    static Vec3d unit(Direction d) { return new Vec3d(d.getOffsetX(), d.getOffsetY(), d.getOffsetZ()); }

    static BlockPos stepping(ClientPlayerEntity p) { return new BlockPos(p.getX(), p.getY() - 1.0e-5, p.getZ()); }
    static BlockPos velocityAffecting(ClientPlayerEntity p) {
        return new BlockPos(p.getX(), p.getBoundingBox().minY - 0.5000001, p.getZ());
    }

    /** The block under the player's feet that is nearest to the player, as later versions track it. */
    static Optional<BlockPos> support(ClientPlayerEntity p) {
        if (!p.isOnGround()) return Optional.empty();
        Box feet = p.getBoundingBox();
        Box probe = new Box(feet.minX, feet.minY - 1.0e-6, feet.minZ, feet.maxX, feet.minY, feet.maxZ);
        BlockPos best = null;
        double nearest = Double.POSITIVE_INFINITY;
        for (BlockPos pos : BlockPos.iterate(new BlockPos(probe.minX, probe.minY - 1, probe.minZ),
                new BlockPos(probe.maxX, probe.maxY, probe.maxZ))) {
            for (Box box : p.world.getBlockState(pos).getCollisionShape(p.world, pos).getBoundingBoxes()) {
                if (!box.offset(pos).intersects(probe)) continue;
                double distance = pos.getSquaredDistance(p.getPos(), true);
                if (distance < nearest) {
                    nearest = distance;
                    best = pos.toImmutable();
                }
            }
        }
        return Optional.ofNullable(best);
    }

    static double gravity(ClientPlayerEntity p) {
        if (p.hasNoGravity()) return 0;
        return p.getVelocity().y <= 0 && p.hasStatusEffect(StatusEffects.SLOW_FALLING) ? .01 : .08;
    }
    static float jumpBoost(ClientPlayerEntity p) {
        return p.hasStatusEffect(StatusEffects.JUMP_BOOST)
                ? .1f * (p.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier() + 1) : 0;
    }
    static Vec3d collide(Entity entity, Vec3d movement, Box box, World world) {
        return Entity.adjustMovementForCollisions(entity, movement, box, world,
                net.minecraft.block.ShapeContext.of(entity), new ReusableStream<VoxelShape>(Stream.empty()));
    }

    static double clamp(double value, double min, double max) { return Math.min(max, Math.max(value, min)); }
    static float clamp(float value, float min, float max) { return Math.min(max, Math.max(value, min)); }
    static int clamp(long value, int min, int max) { return (int) Math.min(max, Math.max(value, min)); }
    static long clamp(long value, long min, long max) { return Math.min(max, Math.max(value, min)); }
}
