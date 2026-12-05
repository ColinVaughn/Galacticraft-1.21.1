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
import dev.galacticraft.mod.client.render.entity.model.LavaBombModel;
import dev.galacticraft.mod.content.entity.venus.LavaBombEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class LavaBombRenderer extends EntityRenderer<LavaBombEntity> {
    private static final ResourceLocation TEXTURE = Constant.id("textures/entity/venus/lava_bomb.png");
    private static final ResourceLocation EMISSIVE = Constant.id("textures/entity/venus/lava_bomb_emissive.png");
    private final LavaBombModel model;

    public LavaBombRenderer(EntityRendererProvider.Context context) {
        super(context);
        // Baked directly rather than registered: there is nothing for resource packs to swap.
        this.model = new LavaBombModel(LavaBombModel.createBodyLayer().bakeRoot());
        this.shadowRadius = 0.3F;
    }

    @Override
    public void render(LavaBombEntity entity, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = entity.tickCount + partialTick;
        float spin = (entity.getId() % 7) * 0.13F + 0.35F;
        pose.pushPose();
        pose.translate(0.0F, 0.25F, 0.0F);
        pose.mulPose(Axis.YP.rotation(entity.getId() * 1.7F));
        pose.mulPose(Axis.XP.rotation(age * spin));
        pose.mulPose(Axis.ZP.rotation(age * spin * 0.6F));
        pose.scale(-1.0F, -1.0F, 1.0F);
        this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE)), light, OverlayTexture.NO_OVERLAY, -1);
        this.model.renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(EMISSIVE)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, -1);
        pose.popPose();
        super.render(entity, yaw, partialTick, pose, buffers, light);
    }

    @Override
    public @NotNull ResourceLocation getTextureLocation(LavaBombEntity entity) {
        return TEXTURE;
    }
}
