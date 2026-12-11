package dev.velz.hitboxes;

import java.util.Optional;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.AmbientCreature;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class HitboxLogic {
    /** Jarak serang vanilla (survival). Server tetap memvalidasi jarak sendiri. */
    public static final double REACH = 3.0D;

    private HitboxLogic() {}

    /** Apakah entity ini termasuk target yang hitbox-nya diperbesar. */
    public static boolean matches(Entity e, Minecraft mc) {
        if (!(e instanceof LivingEntity) || e == mc.player || !e.isAlive() || e.isSpectator()) return false;
        if (e instanceof Player) return HitboxConfig.players;
        if (e instanceof Enemy) return HitboxConfig.mobs;
        if (e instanceof Animal || e instanceof WaterAnimal || e instanceof AmbientCreature) return HitboxConfig.animals;
        return false;
    }

    public static AABB expand(AABB box) {
        double w = HitboxConfig.extraWidth();
        return box.inflate(w, HitboxConfig.extraHeight(), w);
    }

    /** Dipanggil tiap awal tick: kalau crosshair kena hitbox yang diperbesar, jadikan itu target vanilla. */
    public static void tick(Minecraft mc) {
        if (!HitboxConfig.enabled || mc.player == null || mc.level == null || mc.gameMode == null || mc.screen != null) return;
        if (HitboxConfig.width == 0 && HitboxConfig.height == 0) return;
        Entity cam = mc.getCameraEntity();
        if (cam == null) return;

        Vec3 eye = cam.getEyePosition(1.0F);
        Vec3 look = cam.getViewVector(1.0F);
        Vec3 end = eye.add(look.x * REACH, look.y * REACH, look.z * REACH);
        double maxInflate = Math.max(HitboxConfig.extraWidth(), HitboxConfig.extraHeight());
        AABB search = cam.getBoundingBox().expandTowards(look.x * REACH, look.y * REACH, look.z * REACH).inflate(maxInflate + 1.0D);

        Entity best = null;
        Vec3 bestPos = null;
        double bestDist = Double.MAX_VALUE;

        for (Entity e : mc.level.getEntities(cam, search, x -> matches(x, mc))) {
            if (e.isPassengerOfSameVehicle(cam)) continue;
            AABB box = expand(e.getBoundingBox());
            Vec3 hit;
            if (box.contains(eye)) {
                hit = eye;
            } else {
                Optional<Vec3> o = box.clip(eye, end);
                if (!o.isPresent()) continue;
                hit = o.get();
            }
            double d = eye.distanceToSqr(hit);
            if (d < bestDist) {
                bestDist = d;
                best = e;
                bestPos = hit;
            }
        }
        if (best == null) return;

        // Target entity vanilla yang lebih dekat/sama tetap dipakai.
        HitResult cur = mc.hitResult;
        if (cur instanceof EntityHitResult && cur.getLocation().distanceToSqr(eye) <= bestDist) return;

        // Blok yang menghalangi.
        BlockHitResult bh = mc.level.clip(new ClipContext(eye, bestPos, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, cam));
        if (bh.getType() != HitResult.Type.MISS) return;

        mc.hitResult = new EntityHitResult(best, bestPos);
        mc.crosshairPickEntity = best;
    }
}
