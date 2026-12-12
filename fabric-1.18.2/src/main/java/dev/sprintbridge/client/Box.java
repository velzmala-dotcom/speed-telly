package dev.sprintbridge.client;

import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

/** The 1.8/1.12 style axis-aligned box the shared logic is written against. */
final class Box {
    final double minX,minY,minZ,maxX,maxY,maxZ;
    Box(double x,double y,double z,double x2,double y2,double z2) {
        minX=Math.min(x,x2); minY=Math.min(y,y2); minZ=Math.min(z,z2);
        maxX=Math.max(x,x2); maxY=Math.max(y,y2); maxZ=Math.max(z,z2);
    }
    Box(BlockPos p) { this(p.getX(),p.getY(),p.getZ(),p.getX()+1,p.getY()+1,p.getZ()+1); }
    Box(net.minecraft.util.math.Box b) { this(b.minX,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ); }
    net.minecraft.util.math.Box nativeBox() { return new net.minecraft.util.math.Box(minX,minY,minZ,maxX,maxY,maxZ); }
    Box offset(double x,double y,double z) { return new Box(minX+x,minY+y,minZ+z,maxX+x,maxY+y,maxZ+z); }
    Box offset(Vec3d v) { return offset(v.x,v.y,v.z); }
    Box offset(BlockPos p) { return offset(p.getX(),p.getY(),p.getZ()); }
    Box grow(double x,double y,double z) { return new Box(minX-x,minY-y,minZ-z,maxX+x,maxY+y,maxZ+z); }
    Box grow(double v) { return grow(v,v,v); }
    Box expand(double x,double y,double z) {
        return new Box(x<0?minX+x:minX,y<0?minY+y:minY,z<0?minZ+z:minZ,x>0?maxX+x:maxX,y>0?maxY+y:maxY,z>0?maxZ+z:maxZ);
    }
    Box contract(double x,double y,double z) { return grow(-x,-y,-z); }
    boolean intersects(Box o) { return intersects(o.minX,o.minY,o.minZ,o.maxX,o.maxY,o.maxZ); }
    boolean intersects(double x1,double y1,double z1,double x2,double y2,double z2) {
        return minX<x2 && maxX>x1 && minY<y2 && maxY>y1 && minZ<z2 && maxZ>z1;
    }
    boolean contains(net.minecraft.util.math.Vec3d v) { return v.x>minX && v.x<maxX && v.y>minY && v.y<maxY && v.z>minZ && v.z<maxZ; }
    Vec3d center() { return new Vec3d((minX+maxX)/2,(minY+maxY)/2,(minZ+maxZ)/2); }
    double getMin(Direction.Axis a) { return a==Direction.Axis.X ? minX : a==Direction.Axis.Y ? minY : minZ; }
    double getMax(Direction.Axis a) { return a==Direction.Axis.X ? maxX : a==Direction.Axis.Y ? maxY : maxZ; }
    /** Closest hit of the segment against block-local boxes placed at {@code p}. */
    static RayTraceResult raycast(List<Box> boxes,Vec3d eye,Vec3d end,BlockPos p) {
        RayTraceResult best=null;
        net.minecraft.util.math.Vec3d from=eye.nativeVec(), to=end.nativeVec();
        for(Box box:boxes) {
            net.minecraft.util.math.Box world=box.offset(p).nativeBox();
            net.minecraft.util.hit.BlockHitResult hit=net.minecraft.util.math.Box.raycast(java.util.Collections.singletonList(world),from,to,p);
            if(hit!=null && (best==null || from.squaredDistanceTo(hit.getPos())<from.squaredDistanceTo(best.hitVec)))
                best=new RayTraceResult(hit.getPos(),hit.getSide(),p);
        }
        return best;
    }
}
