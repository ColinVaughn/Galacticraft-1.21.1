/*
 * Copyright (c) 2019-2026 Team Galacticraft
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

package dev.galacticraft.mod.client.model;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.ShaderPackCompat;
import net.fabricmc.fabric.api.client.rendering.v1.CoreShaderRegistrationCallback;
import net.minecraft.Util;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiFunction;

public class GCRenderTypes {
    public static final ResourceLocation OBJ_ATLAS = Constant.id("textures/atlas/obj.png");

    @Nullable
    private static ShaderInstance rendertypeBubbleShader;

    @Nullable
    private static ShaderInstance spaceStarShader;

    @Nullable
    private static ShaderInstance spaceGalaxyShader;

    @Nullable
    private static ShaderInstance spacePlanetShader;
    private static ShaderInstance skyLayerShader;

    public static final RenderStateShard.ShaderStateShard BUBBLE_SHADER = new RenderStateShard.ShaderStateShard(
            GCRenderTypes::getRendertypeBubbleShader
    );

    @Nullable
    public static ShaderInstance getRendertypeBubbleShader() {
        return rendertypeBubbleShader;
    }

    @Nullable
    public static ShaderInstance getSpaceStarShader() {
        return spaceStarShader;
    }

    @Nullable
    public static ShaderInstance getSpaceGalaxyShader() {
        return spaceGalaxyShader;
    }

    public static @Nullable ShaderInstance getSpacePlanetShader() {
        return spacePlanetShader;
    }

    public static @Nullable ShaderInstance getSkyLayerShader() {
        return skyLayerShader;
    }

    public static final BiFunction<ResourceLocation, Boolean, RenderType> OBJ = Util.memoize(
            (texture, composite) -> {
                return RenderType.create("rocket", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.TRIANGLES, RenderType.TRANSIENT_BUFFER_SIZE, true, false, RenderType.CompositeState.builder()
                        .setShaderState(RenderType.RENDERTYPE_ENTITY_CUTOUT_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setTransparencyState(RenderType.NO_TRANSPARENCY)
                        .setCullState(RenderType.NO_CULL)
                        .setLightmapState(RenderType.LIGHTMAP)
                        .setOverlayState(RenderType.OVERLAY)
                        .createCompositeState(true));
            }
    );

    private static final BiFunction<ResourceLocation, Boolean, RenderType> OBJ_TRANSLUCENT = Util.memoize(
            (texture, outline) -> RenderType.create("galacticraft_obj_translucent", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.TRIANGLES, RenderType.TRANSIENT_BUFFER_SIZE, false, true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RenderType.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                            .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                            .setCullState(RenderType.NO_CULL)
                            // Glass must not hide a passenger rendered later in the entity batch.
                            .setWriteMaskState(RenderType.COLOR_WRITE)
                            .setLightmapState(RenderType.LIGHTMAP)
                            .setOverlayState(RenderType.OVERLAY)
                            .createCompositeState(outline)));

    private static final BiFunction<ResourceLocation, Boolean, RenderType> BUBBLE = Util.memoize(
            ((texture, composite) -> {
                RenderType.CompositeState compositeState = RenderType.CompositeState.builder()
                        .setShaderState(BUBBLE_SHADER)
                        .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                        .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                        .setCullState(RenderType.NO_CULL)
                        .setWriteMaskState(RenderType.COLOR_WRITE)
                        .setOverlayState(RenderType.OVERLAY)
                        .createCompositeState(composite);
                return RenderType.create("entity_bubble", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.TRIANGLES, RenderType.TRANSIENT_BUFFER_SIZE, false, true, compositeState);
            })
    );

    private static final BiFunction<ResourceLocation, Boolean, RenderType> SHADER_PACK_BUBBLE = Util.memoize(
            (texture, outline) -> RenderType.create("galacticraft_bubble_translucent", DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.TRIANGLES, RenderType.TRANSIENT_BUFFER_SIZE, false, true,
                    RenderType.CompositeState.builder()
                            .setShaderState(RenderType.RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new RenderStateShard.TextureStateShard(texture, false, false))
                            .setTransparencyState(RenderType.TRANSLUCENT_TRANSPARENCY)
                            .setCullState(RenderType.NO_CULL)
                            .setWriteMaskState(RenderType.COLOR_WRITE)
                            .setLightmapState(RenderType.LIGHTMAP)
                            .setOverlayState(RenderType.OVERLAY)
                            .createCompositeState(outline)));

    public static RenderType obj(ResourceLocation texture) {
        return obj(texture, true);
    }

    public static RenderType obj(ResourceLocation texture, boolean outline) {
        return OBJ.apply(texture, outline);
    }

    public static RenderType objTranslucent(ResourceLocation texture) {
        return OBJ_TRANSLUCENT.apply(texture, true);
    }

    public static RenderType bubble(ResourceLocation texture, boolean outline) {
        return (ShaderPackCompat.isActive() ? SHADER_PACK_BUBBLE : BUBBLE).apply(texture, outline);
    }

    public static RenderType bubble(ResourceLocation texture) {
        return bubble(texture, true);
    }

    public static void init() {
        CoreShaderRegistrationCallback.EVENT.register(context -> {
            context.register(Constant.id("rendertype_bubble"), DefaultVertexFormat.NEW_ENTITY, shader -> rendertypeBubbleShader = shader);
            context.register(Constant.id("space_star"), DefaultVertexFormat.POSITION_TEX_COLOR, shader -> spaceStarShader = shader);
            context.register(Constant.id("space_galaxy"), DefaultVertexFormat.POSITION, shader -> spaceGalaxyShader = shader);
            context.register(Constant.id("space_planet"), DefaultVertexFormat.POSITION_TEX_COLOR, shader -> spacePlanetShader = shader);
            context.register(Constant.id("sky_layer"), DefaultVertexFormat.POSITION, shader -> skyLayerShader = shader);
        });
    }
}
