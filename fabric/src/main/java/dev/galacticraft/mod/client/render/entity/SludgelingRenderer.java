/*
 * Copyright (c) 2026 Colin Vaughn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package dev.galacticraft.mod.client.render.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.model.MeteorDefenseModel;
import dev.galacticraft.mod.content.entity.mars.SludgelingEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class SludgelingRenderer extends EntityRenderer<SludgelingEntity> {
    private static final ResourceLocation TEXTURE = Constant.id("textures/entity/mars/sludgeling.png");

    private final MeteorDefenseModel model;

    public SludgelingRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0.2F;
        this.model = new MeteorDefenseModel(context.getResourceManager(), "entity/mars", "sludgeling");
    }

    private void play(String name, double seconds, float weight) {
        String clip = "animation.sludgeling." + name;
        if (this.model.hasAnimation(clip)) this.model.animate(clip, seconds, weight);
    }

    @Override
    public void render(SludgelingEntity entity, float yaw, float partialTick, PoseStack poses, MultiBufferSource buffers, int light) {
        double time = entity.tickCount + partialTick;
        this.model.reset();
        if (entity.deathTime > 0) {
            this.play("death", (entity.deathTime + partialTick) / 20.0, 1.0F);
        } else {
            float speed = (float) Math.sqrt(Mth.square(entity.getX() - entity.xo) + Mth.square(entity.getZ() - entity.zo));
            float crawl = Mth.clamp(speed / 0.06F, 0.0F, 1.0F);
            this.play("idle", time / 20.0 + (entity.getId() % 7) * 0.21, 1.0F - crawl);
            this.play("crawl", entity.walkAnimation.position(partialTick) * 0.1, crawl);
            double attack = (time - entity.attackAnimStart) / 20.0;
            if (attack >= 0 && attack < 0.3) this.play("attack", attack, 1.0F);
        }

        poses.pushPose();
        poses.mulPose(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
        this.model.render(poses, buffers.getBuffer(RenderType.entityCutout(TEXTURE)), light,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), -1);
        poses.popPose();
        super.render(entity, yaw, partialTick, poses, buffers, light);
    }

    @Override
    public ResourceLocation getTextureLocation(SludgelingEntity entity) {
        return TEXTURE;
    }
}
