package dev.sprintbridge.client;

import dev.sprintbridge.client.mixin.BlockItemAccessor;
import dev.sprintbridge.client.mixin.ClientUseAccessor;
import dev.sprintbridge.client.mixin.JumpCooldownAccessor;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

/** The Minecraft calls the 1.8.9/1.12.2 logic was written against, expressed for 1.20.1. */
final class Legacy {
    private Legacy() {}

    static int jumpCooldown(ClientPlayerEntity player) { return ((JumpCooldownAccessor) player).sprintbridge$getJumpCooldown(); }
    static void use(MinecraftClient mc) { ((ClientUseAccessor) mc).sprintbridge$use(); }
    static KeyBinding bind(String id, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.sprintbridge." + id, code, "key.categories.movement"));
    }
    static BlockPos blockPos(int x, int y, int z) { return new BlockPos(x, y, z); }
    static BlockPos blockPos(double x, double y, double z) { return BlockPos.ofFloored(x, y, z); }

    static float lerp(float delta, float start, float end) { return start + delta * (end - start); }
    static float wrap(float v) { return MathHelper.wrapDegrees(v); }
    static double wrap(double v) { return MathHelper.wrapDegrees(v); }
    static float clamp(float v, float lo, float hi) { return Math.min(hi, Math.max(lo, v)); }
    static double clamp(double v, double lo, double hi) { return Math.min(hi, Math.max(lo, v)); }
    static int clamp(int v, int lo, int hi) { return Math.min(hi, Math.max(lo, v)); }
    static long clamp(long v, long lo, long hi) { return Math.min(hi, Math.max(lo, v)); }
    static String readString(Path p) throws IOException { return new String(Files.readAllBytes(p), StandardCharsets.UTF_8); }
    static void writeString(Path p, String s) throws IOException { writeString(p, s, StandardCharsets.UTF_8); }
    static void writeString(Path p, String s, Charset cs) throws IOException { Files.createDirectories(p.getParent()); Files.write(p, s.getBytes(cs)); }

    static Vec3d unit(Direction f) { return new Vec3d(f.getOffsetX(), f.getOffsetY(), f.getOffsetZ()); }
    static Vec3d rotation(float pitch, float yaw) {
        float c = MathHelper.cos(-yaw * .017453292F - (float) Math.PI), s = MathHelper.sin(-yaw * .017453292F - (float) Math.PI);
        float h = -MathHelper.cos(-pitch * .017453292F);
        return new Vec3d(s * h, MathHelper.sin(-pitch * .017453292F), c * h);
    }
    static Vec3d vec(net.minecraft.util.math.Vec3d v) { return new Vec3d(v.x, v.y, v.z); }
    static Vec3d getEntityPos(ClientPlayerEntity p) { return new Vec3d(p.getX(), p.getY(), p.getZ()); }
    static Vec3d getVelocity(ClientPlayerEntity p) { net.minecraft.util.math.Vec3d v = p.getVelocity(); return new Vec3d(v.x, v.y, v.z); }
    static Vec3d getEyePos(ClientPlayerEntity p) { return new Vec3d(p.getX(), p.getEyeY(), p.getZ()); }
    static double getEyeY(ClientPlayerEntity p) { return p.getEyeY(); }
    static Box getBoundingBox(ClientPlayerEntity p) { return new Box(p.getBoundingBox()); }
    static double getBlockInteractionRange(ClientPlayerEntity p) { return MinecraftClient.getInstance().interactionManager.getReachDistance(); }
    static int getBlockX(ClientPlayerEntity p) { return MathHelper.floor(p.getX()); }
    static int getBlockZ(ClientPlayerEntity p) { return MathHelper.floor(p.getZ()); }
    static BlockPos stepping(ClientPlayerEntity p) { return blockPos(p.getX(), p.getY() - .001, p.getZ()); }

    static Optional<BlockPos> support(ClientPlayerEntity p) {
        if (!p.isOnGround()) return Optional.empty();
        Box feet = getBoundingBox(p);
        Optional<BlockPos> current = supportAt(p, feet);
        if (current.isPresent()) return current;
        // 1.8 resolves the downward collision before applying horizontal travel.
        // On an overhanging landing the supporting block is beneath the previous footprint.
        return supportAt(p, feet.offset(p.prevX - p.getX(), 0, p.prevZ - p.getZ()));
    }
    private static Optional<BlockPos> supportAt(ClientPlayerEntity p, Box feet) {
        BlockPos best = null;
        double nearest = Double.POSITIVE_INFINITY;
        for (BlockPos pos : BlockPos.iterate(blockPos(feet.minX, feet.minY - .001, feet.minZ), blockPos(feet.maxX, feet.minY - .001, feet.maxZ))) {
            for (Box box : shape((ClientWorld) p.getWorld(), pos)) {
                if (Math.abs(pos.getY() + box.maxY - feet.minY) > .001 || !feet.offset(0, -.001, 0).intersects(box.offset(pos.getX(), pos.getY(), pos.getZ()))) continue;
                double dist = Vec3d.ofCenter(pos).squaredDistanceTo(getEntityPos(p));
                if (dist < nearest) { best = pos.toImmutable(); nearest = dist; }
            }
        }
        return Optional.ofNullable(best);
    }
    static List<Box> shape(ClientWorld w, BlockPos p) {
        VoxelShape shape = w.getBlockState(p).getCollisionShape(w, p);
        List<Box> local = new ArrayList<>();
        for (net.minecraft.util.math.Box b : shape.getBoundingBoxes()) local.add(new Box(b));
        return local;
    }
    static boolean noCollisions(ClientWorld w, ClientPlayerEntity p, Box box) { return w.isSpaceEmpty(p, box.nativeBox()); }
    static Vec3d adjustMovementForCollisions(ClientPlayerEntity player, Vec3d v, Box box, ClientWorld w, List<?> ignored) {
        net.minecraft.util.math.Box b = box.nativeBox();
        List<VoxelShape> shapes = new ArrayList<>();
        for (VoxelShape s : w.getBlockCollisions(player, b.stretch(v.x, v.y, v.z))) shapes.add(s);
        double x = v.x, y = v.y, z = v.z;
        for (VoxelShape s : shapes) y = s.calculateMaxDistance(Direction.Axis.Y, b, y);
        b = b.offset(0, y, 0);
        for (VoxelShape s : shapes) x = s.calculateMaxDistance(Direction.Axis.X, b, x);
        b = b.offset(x, 0, 0);
        for (VoxelShape s : shapes) z = s.calculateMaxDistance(Direction.Axis.Z, b, z);
        return new Vec3d(x, y, z);
    }
    static RayTraceResult raycast(ClientWorld w, Vec3d eye, Vec3d end) {
        BlockHitResult hit = w.raycast(new RaycastContext(eye.nativeVec(), end.nativeVec(),
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, MinecraftClient.getInstance().player));
        if (hit != null && hit.getType() == HitResult.Type.BLOCK) return new RayTraceResult(hit.getPos(), hit.getSide(), hit.getBlockPos());
        return new RayTraceResult(RayTraceResult.Type.MISS, end.nativeVec(), null, blockPos(end.x, end.y, end.z));
    }
    static RayTraceResult mouseOver(MinecraftClient client) {
        HitResult hit = client.crosshairTarget;
        if (hit == null) return null;
        if (hit instanceof BlockHitResult && hit.getType() == HitResult.Type.BLOCK) {
            BlockHitResult b = (BlockHitResult) hit;
            return new RayTraceResult(b.getPos(), b.getSide(), b.getBlockPos());
        }
        BlockPos at = blockPos(hit.getPos().x, hit.getPos().y, hit.getPos().z);
        return new RayTraceResult(hit instanceof EntityHitResult ? RayTraceResult.Type.ENTITY : RayTraceResult.Type.MISS, hit.getPos(), null, at);
    }
    static int axis(BlockPos p, Direction.Axis a) { return a == Direction.Axis.X ? p.getX() : a == Direction.Axis.Z ? p.getZ() : p.getY(); }
    static int count(ItemStack s) { return s == null || s.isEmpty() ? 0 : s.getCount(); }
    static Item item(ItemStack s) { return s == null || s.isEmpty() ? null : s.getItem(); }
    static boolean replaceable(World w, BlockPos p) { return w.getBlockState(p).isReplaceable(); }
    static BlockPos destination(ClientPlayerEntity p, RayTraceResult hit) {
        return replaceable(p.getWorld(), hit.getBlockPos()) ? hit.getBlockPos() : hit.getBlockPos().offset(hit.sideHit);
    }
    static boolean canPlace(ClientPlayerEntity p, RayTraceResult hit) {
        ItemStack stack = p.getMainHandStack();
        if (!(item(stack) instanceof BlockItem)) return false;
        ItemPlacementContext context = new ItemPlacementContext(p, Hand.MAIN_HAND, stack,
                new BlockHitResult(hit.hitVec, hit.sideHit, hit.getBlockPos(), false));
        BlockState state = context.canPlace() ? ((BlockItemAccessor) item(stack)).sprintbridge$placementState(context) : null;
        return state != null;
    }
    static double jumpBoost(ClientPlayerEntity p) {
        return p.hasStatusEffect(StatusEffects.JUMP_BOOST) ? (p.getStatusEffect(StatusEffects.JUMP_BOOST).getAmplifier() + 1) * .1 : 0;
    }
}
