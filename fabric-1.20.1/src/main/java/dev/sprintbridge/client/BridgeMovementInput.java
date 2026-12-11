package dev.sprintbridge.client;

import dev.sprintbridge.core.BridgeCycle.Stage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;

/** Convert the active bridge's directional input to the legacy airborne input scale. */
final class BridgeMovementInput extends Input {
    private final ClientPlayerEntity player;
    private final Input original;
    private double targetX, targetZ, speedX, speedZ;
    private boolean tracking;
    private double laneSin,laneCos;

    private BridgeMovementInput(ClientPlayerEntity player) {
        this.player=player;
        original=player.input;
    }
    static void prepare(ClientPlayerEntity player) {
        if (player!=null && player.input!=null && player.input.getClass()==KeyboardInput.class)
            player.input=new BridgeMovementInput(player);
    }
    // The movement adapter already tracks the modern horizontal trajectory. Read it for
    // steering decisions only. Placement rays and support checks use the actual world.
    private static BridgeMovementInput forecast(ClientPlayerEntity player) {
        if (!(player.input instanceof BridgeMovementInput)) return null;
        BridgeMovementInput input = (BridgeMovementInput) player.input;
        return input.tracking && !player.horizontalCollision
                && Math.hypot(input.targetX - player.getX(), input.targetZ - player.getZ()) <= .15 ? input : null;
    }
    static Vec3d steeringPosition(ClientPlayerEntity player) {
        BridgeMovementInput input = forecast(player);
        return input == null ? Legacy.getEntityPos(player) : new Vec3d(input.targetX, player.getY(), input.targetZ);
    }
    static Vec3d steeringVelocity(ClientPlayerEntity player) {
        BridgeMovementInput input = forecast(player);
        return input == null ? Legacy.getVelocity(player) : new Vec3d(input.speedX, player.getVelocity().y, input.speedZ);
    }
    static boolean hasForecast(ClientPlayerEntity player) {
        return forecast(player) != null;
    }
    @Override public void tick(boolean slowDown, float slowDownFactor) {
        original.tick(slowDown, slowDownFactor);
        pressingForward=original.pressingForward; pressingBack=original.pressingBack;
        pressingLeft=original.pressingLeft; pressingRight=original.pressingRight;
        movementForward=original.movementForward;
        movementSideways=original.movementSideways;
        jumping=original.jumping;
        sneaking=original.sneaking;
        // These phases select actual keys. Pass W and the Space tap straight through
        // during the setup, and let vanilla apply the chained flat's directional keys.
        Stage stage = SprintBridge.CYCLE.stage();
        boolean runUp = stage == Stage.RUN_UP || stage == Stage.RUN_UP_TAKEOFF || stage == Stage.RUN_UP_FLIGHT;
        if (SprintBridge.held() && (runUp || SprintBridge.nativeFlatRun())) {
            tracking = false;
            return;
        }
        if (!SprintBridge.held() || !SprintBridge.CYCLE.moving() || player.horizontalCollision
                || player.getAbilities().flying || player.isTouchingWater() || player.isInLava() || sneaking) {
            tracking=false;
            if (!SprintBridge.held() || SprintBridge.CYCLE.stage()==Stage.RUN_UP) {
                double heading=Math.toRadians(Math.round(player.getYaw()/90f)*90);
                laneSin=Math.sin(heading); laneCos=Math.cos(heading);
            }
            return;
        }
        if (!tracking || Math.hypot(targetX-player.getX(),targetZ-player.getZ())>.15) {
            targetX=player.getX();
            targetZ=player.getZ();
            speedX=player.getVelocity().x;
            speedZ=player.getVelocity().z;
            tracking=true;
            double heading=Math.toRadians(Math.round(player.getYaw()/90f)*90);
            laneSin=Math.sin(heading); laneCos=Math.cos(heading);
        }
        float yaw=player.getYaw() * 0.017453292F;
        double cos=net.minecraft.util.math.MathHelper.cos(yaw), sin=net.minecraft.util.math.MathHelper.sin(yaw);
        float forward=movementForward, side=movementSideways;
        double length=Math.hypot(side,forward);
        boolean sprint=forward>=.8f && player.getHungerManager().getFoodLevel()>6 && MinecraftClient.getInstance().options.sprintKey.isPressed();
        double drag=.91f;
        double base=sprint?.025999999f:.02f;
        double oldBase=(player.isSprinting() ? .025999999f : .02f);
        double impulseX=0,impulseZ=0;
        if (player.isOnGround()) {
            net.minecraft.util.math.BlockPos ground=Legacy.blockPos(player.getX(),player.getBoundingBox().minY-1,player.getZ());
            float friction=player.getWorld().getBlockState(ground).getBlock().getSlipperiness();
            drag=friction*.91f;
            double attribute=player.getAttributeValue(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED);
            float groundSpeed=(float)(attribute*(sprint?1.3:1)/(player.isSprinting()?1.3:1));
            base=groundSpeed*(.21600002f/(friction*friction*friction));
            oldBase=groundSpeed*(.16277136f/((float)drag*(float)drag*(float)drag));
            if (jumping && sprint) {
                impulseX=-.2*sin;
                impulseZ=.2*cos;
            }
        }
        if (speedX*speedX+speedZ*speedZ<9.0e-6) speedX=speedZ=0;
        double scale=base*.98f/Math.max(1,.98f*length);
        speedX+=impulseX+(side*cos-forward*sin)*scale;
        speedZ+=impulseZ+(forward*cos+side*sin)*scale;
        targetX+=speedX;
        targetZ+=speedZ;
        speedX*=drag;
        speedZ*=drag;
        if (length==0 || oldBase<=0) return;
        double nx=Math.abs(player.getVelocity().x)<.003?0:player.getVelocity().x;
        double nz=Math.abs(player.getVelocity().z)<.003?0:player.getVelocity().z;
        double x=(targetX-player.getX()-nx-impulseX)/oldBase;
        double z=(targetZ-player.getZ()-nz-impulseZ)/oldBase;
        // Lateral clearance selects the face for the next Classic. Preserve the
        // attainable sideways component before allocating the remaining forward input.
        double across=Legacy.clamp(x*laneCos+z*laneSin,-1,1);
        double left=Math.sqrt(Math.max(0,1-across*across));
        double along=Legacy.clamp(-x*laneSin+z*laneCos,-left,left);
        x=across*laneCos-along*laneSin;
        z=across*laneSin+along*laneCos;
        double newSide=(x*cos+z*sin)/.98;
        double newForward=(z*cos-x*sin)/.98;
        if (forward>0 && newForward>0 && newForward<.81) {
            newSide*=.81/newForward;
            newForward=.81;
        }
        movementSideways=(float)Legacy.clamp(newSide,side>0?0:side<0?-1:-.4,side<0?0:side>0?1:.4);
        movementForward=(float)Legacy.clamp(newForward,forward<0?-1:forward>0?.81:-.4,forward>0?1:forward<0?0:.4);
    }
}
