package dev.sprintbridge.client;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** The 1.8/1.12 shaped hit result used by the shared logic. */
final class RayTraceResult {
    enum Type { MISS, BLOCK, ENTITY }
    final Type typeOfHit;
    final net.minecraft.util.math.Vec3d hitVec;
    final Direction sideHit;
    private final BlockPos pos;
    RayTraceResult(Type type,net.minecraft.util.math.Vec3d hit,Direction side,BlockPos pos) {
        this.typeOfHit=type; this.hitVec=hit; this.sideHit=side; this.pos=pos;
    }
    RayTraceResult(net.minecraft.util.math.Vec3d hit,Direction side,BlockPos pos) { this(Type.BLOCK,hit,side,pos); }
    BlockPos getBlockPos() { return pos; }
}
