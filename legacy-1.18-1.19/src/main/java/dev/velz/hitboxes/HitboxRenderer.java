package dev.velz.hitboxes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Gambar kotak hitbox seperti F3+B: putih = hitbox asli, merah = hitbox yang diperbesar. */
public final class HitboxRenderer {
    private HitboxRenderer() {}

    public static void register() {
        WorldRenderEvents.AFTER_ENTITIES.register(HitboxRenderer::render);
    }

    private static void render(WorldRenderContext ctx) {
        if (!HitboxConfig.enabled || !HitboxConfig.showBox) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) return;
        MultiBufferSource consumers = ctx.consumers();
        PoseStack ps = ctx.matrixStack();
        if (consumers == null || ps == null) return;

        float pt = Compat.partialTick(ctx);
        Vec3 cam = ctx.camera().getPosition();
        VertexConsumer vc = consumers.getBuffer(RenderType.lines());

        ps.pushPose();
        ps.translate(-cam.x, -cam.y, -cam.z);
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!HitboxLogic.matches(e, mc)) continue;
            if (e.distanceToSqr(mc.player) > 48.0D * 48.0D) continue;
            Vec3 off = e.getPosition(pt).subtract(e.position());
            AABB base = e.getBoundingBox().move(off.x, off.y, off.z);
            LevelRenderer.renderLineBox(ps, vc, base, 1.0F, 1.0F, 1.0F, 1.0F);
            LevelRenderer.renderLineBox(ps, vc, HitboxLogic.expand(base), 1.0F, 0.15F, 0.15F, 1.0F);
        }
        ps.popPose();

        if (consumers instanceof MultiBufferSource.BufferSource) {
            ((MultiBufferSource.BufferSource) consumers).endBatch(RenderType.lines());
        }
    }
}
