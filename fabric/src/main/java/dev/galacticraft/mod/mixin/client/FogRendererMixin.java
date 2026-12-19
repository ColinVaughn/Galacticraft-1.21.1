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

package dev.galacticraft.mod.mixin.client;

import dev.galacticraft.api.universe.celestialbody.CelestialBodyTags;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.client.render.dimension.OverworldRenderer;
import dev.galacticraft.mod.client.render.dimension.JupiterDimensionEffects;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.tag.GCFluidTags;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Shadow private static float fogRed;
    @Shadow private static float fogGreen;
    @Shadow private static float fogBlue;

    @Inject(method = "setupColor", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;clearColor(FFFF)V", remap = false, ordinal = 1))
    private static void gc$setupColor(Camera camera, float partialTicks, ClientLevel clientLevel, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof RocketEntity && player.getY() > Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT && clientLevel.dimension() == Level.OVERWORLD) {
            Vec3 vec3 = OverworldRenderer.getFogColor(clientLevel, partialTicks, camera.getPosition());
            fogRed = (float) vec3.x();
            fogGreen = (float) vec3.y();
            fogBlue = (float) vec3.z();
        }
    }

    @ModifyExpressionValue(method = "setupColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getLookVector()Lorg/joml/Vector3f;"))
    private static Vector3f gc$getSunriseColor(Vector3f original, @Local ClientLevel clientLevel) {
        Player player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof RocketEntity && player.getY() > Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT && clientLevel.dimension() == Level.OVERWORLD) {
            return original.zero();
        }
        return original;
    }

    @Inject(method = "setupColor", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/FogRenderer;getPriorityFogFunction(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/FogRenderer$MobEffectFogFunction;"))
    private static void gc$setupFluidFog(Camera camera, float partialTicks, ClientLevel clientLevel, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        Player player = Minecraft.getInstance().player;
        if (player.isEyeInFluid(GCFluidTags.OIL)) {
            fogRed = 0.0F;
            fogGreen = 0.0F;
            fogBlue = 0.0F;
        } else if (player.isEyeInFluid(GCFluidTags.FUEL)) {
            fogRed = 0.72F;
            fogGreen = 0.58F;
            fogBlue = 0.18F;
        } else if (player.isEyeInFluid(GCFluidTags.SULFURIC_ACID)) {
            fogRed = 0.41F;
            fogGreen = 0.78F;
            fogBlue = 0.25F;
        } else if (player.isEyeInFluid(GCFluidTags.BACTERIAL_SLUDGE)) {
            fogRed = 0.03F;
            fogGreen = 0.25F;
            fogBlue = 0.04F;
        }
    }

    /**
     * Vanilla fades the fog to black near and below the world's floor. On Jupiter the depths glow instead, so the core
     * color is painted over the final fog and clear color once the camera sinks into the heat.
     */
    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void gc$jupiterCoreGlow(Camera camera, float partialTicks, ClientLevel clientLevel, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        if (!clientLevel.dimension().equals(dev.galacticraft.mod.world.dimension.GCDimensions.JUPITER)) return;
        if (camera.getPosition().y > JupiterDimensionEffects.CORE_TOP || camera.getFluidInCamera() != FogType.NONE) return;
        Vec3 glow = JupiterDimensionEffects.INSTANCE.coreFog(clientLevel, partialTicks);
        fogRed = (float) glow.x;
        fogGreen = (float) glow.y;
        fogBlue = (float) glow.z;
        com.mojang.blaze3d.systems.RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    @Inject(method = "setupColor", at = @At("TAIL"))
    private static void gc$volcanicGloom(Camera camera, float partialTicks, ClientLevel clientLevel, int renderDistanceChunks, float bossColorModifier, CallbackInfo ci) {
        if (!clientLevel.dimension().equals(dev.galacticraft.mod.world.dimension.GCDimensions.VENUS) || camera.getFluidInCamera() != FogType.NONE) return;
        float gloom = dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes.gloom(partialTicks) * 0.8F;
        if (gloom <= 0.001F) return;
        fogRed += (0.17F - fogRed) * gloom;
        fogGreen += (0.11F - fogGreen) * gloom;
        fogBlue += (0.08F - fogBlue) * gloom;
        com.mojang.blaze3d.systems.RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0.0F);
    }

    private static float gc$gloom(FogType fogType) {
        Minecraft mc = Minecraft.getInstance();
        if (fogType != FogType.NONE || mc.level == null || !mc.level.dimension().equals(dev.galacticraft.mod.world.dimension.GCDimensions.VENUS)) return 0.0F;
        return dev.galacticraft.mod.client.render.dimension.volcano.ClientVolcanoes.gloom(mc.getTimer().getGameTimeDeltaPartialTick(false));
    }

    @ModifyArg(method = "setupFog", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFogStart(F)V", remap = false), index = 0)
    private static float gc$setShaderFogStart(float start, @Local FogType fogType, @Local(argsOnly = true) FogRenderer.FogMode fogMode) {
        float gloom = gc$gloom(fogType);
        if (gloom > 0.0F) start *= 1.0F - 0.75F * gloom;
        Player player = Minecraft.getInstance().player;
        if (fogType != FogType.NONE) {
            if (player.isEyeInFluid(GCFluidTags.OIL)) {
                return -8.0F;
            } else if (player.isEyeInFluid(GCFluidTags.FUEL)) {
                return -8.0F;
            } else if (player.isEyeInFluid(GCFluidTags.SULFURIC_ACID)) {
                return -8.0F;
            } else if (player.isEyeInFluid(GCFluidTags.BACTERIAL_SLUDGE)) {
                return -8.0F;
            }
        } else if (player != null && player.getVehicle() instanceof RocketEntity) {
            if (player.getY() > Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT + 200) {
                return Float.MAX_VALUE;
            } else {
                float diff = 10.0F * (float) (player.getY() - Constant.OVERWORLD_SKYPROVIDER_STARTHEIGHT);
                if (diff > 0.0F) {
                    return diff * diff;
                }
            }
        }
        if (fogType == FogType.NONE && player != null && CelestialBodyTags.is(player.level(), CelestialBodyTags.GAS_GIANT)
                && !gc$coreSky(fogMode)) {
            return Math.min(start, JupiterDimensionEffects.fogDistance(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y) * 0.25F);
        }
        return start;
    }

    @ModifyArg(method = "setupFog", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderFogEnd(F)V", remap = false), index = 0)
    private static float gc$setShaderFogEnd(float end, @Local FogType fogType, @Local(argsOnly = true) FogRenderer.FogMode fogMode) {
        float gloom = gc$gloom(fogType);
        if (gloom > 0.0F) end *= 1.0F - 0.55F * gloom;
        if (fogType != FogType.NONE) {
            Player player = Minecraft.getInstance().player;
            if (player.isEyeInFluid(GCFluidTags.OIL)) {
                return 8.0F;
            } else if (player.isEyeInFluid(GCFluidTags.FUEL)) {
                return 12.0F;
            } else if (player.isEyeInFluid(GCFluidTags.SULFURIC_ACID)) {
                return 12.0F;
            } else if (player.isEyeInFluid(GCFluidTags.BACTERIAL_SLUDGE)) {
                return 6.0F;
            }
        }
        Player player = Minecraft.getInstance().player;
        if (fogType == FogType.NONE && player != null && CelestialBodyTags.is(player.level(), CelestialBodyTags.GAS_GIANT)
                && !gc$coreSky(fogMode)) {
            return Math.min(end, JupiterDimensionEffects.fogDistance(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y));
        }
        return end;
    }

    /**
     * In Jupiter's core the sky pass keeps vanilla's sky fog, so the dimmer dome overhead shows through and blends into
     * the glowing haze at the horizon: light visibly comes from below. The world itself keeps the close fog.
     */
    private static boolean gc$coreSky(FogRenderer.FogMode fogMode) {
        return fogMode == FogRenderer.FogMode.FOG_SKY
                && JupiterDimensionEffects.coreHeat(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().y) > 0;
    }
}
