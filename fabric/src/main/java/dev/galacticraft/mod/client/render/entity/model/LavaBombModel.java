/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.client.render.entity.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.galacticraft.mod.content.entity.venus.LavaBombEntity;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Every cube is centered on the origin so the renderer can tumble it. Source: art/blockbench/venus/lava_bomb.bbmodel. */
public class LavaBombModel extends EntityModel<LavaBombEntity> {
    private static final String BOMB = "bomb";
    private final ModelPart bomb;

    public LavaBombModel(ModelPart root) {
        this.bomb = root.getChild(BOMB);
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        root.addOrReplaceChild(BOMB, CubeListBuilder.create()
                .texOffs(0, 0).addBox(-3.0F, -3.5F, -3.0F, 6.0F, 7.0F, 6.0F)
                .texOffs(24, 0).addBox(-6.0F, -2.5F, 0.0F, 2.0F, 3.0F, 2.0F)
                .texOffs(24, 5).addBox(4.0F, 0.5F, -2.0F, 2.0F, 2.0F, 2.0F)
                .texOffs(0, 13).addBox(1.0F, -2.0F, -2.5F, 4.0F, 5.0F, 4.0F)
                .texOffs(16, 14).addBox(-5.0F, -3.0F, -1.5F, 4.0F, 4.0F, 4.0F)
                .texOffs(0, 22).addBox(-2.5F, -5.5F, -2.0F, 5.0F, 3.0F, 4.0F)
                .texOffs(18, 22).addBox(-1.0F, 1.5F, -4.5F, 3.0F, 4.0F, 3.0F)
                .texOffs(24, 9).addBox(-0.5F, -1.0F, 2.5F, 2.0F, 3.0F, 2.0F),
                PartPose.ZERO);
        return LayerDefinition.create(mesh, 32, 32);
    }

    @Override
    public void setupAnim(LavaBombEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int light, int overlay, int color) {
        this.bomb.render(poseStack, buffer, light, overlay, color);
    }
}
