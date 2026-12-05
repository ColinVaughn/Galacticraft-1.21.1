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

package dev.galacticraft.test.compat.client;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.item.GCItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;

import static dev.galacticraft.test.compat.client.ClientScenarios.LOGGER;
import static dev.galacticraft.test.compat.client.ClientScenarios.require;

/** Reached by reflection: no compile dependency on LambDynamicLights. */
final class DynamicLightsScenario implements ClientScenario {
    @Override
    public boolean tick(Minecraft client, int ticks) {
        if (ticks < 40) return false;
        try {
            Object ldl = Class.forName("dev.lambdaurora.lambdynlights.LambDynLights").getField("INSTANCE").get(null);
            Object items = ldl.getClass().getMethod("itemLightSourceManager").invoke(ldl);
            var itemLuminance = Class.forName("dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager")
                    .getMethod("getLuminance", ItemStack.class, boolean.class);
            Map<Item, Integer> expected = Map.of(
                    Items.TORCH, 14, // control: LambDynamicLights' own file
                    Items.STONE, 0, // control: nothing glows by default
                    BuiltInRegistries.ITEM.get(Constant.id("glowstone_torch")), 14,
                    BuiltInRegistries.ITEM.get(Constant.id("helion_nodules")), 8,
                    BuiltInRegistries.ITEM.get(Constant.id("mercury_crystal_cluster")), 9,
                    GCItems.HOT_THROWABLE_METEOR_CHUNK, 10);
            for (var entry : expected.entrySet()) {
                int luminance = (int) itemLuminance.invoke(items, new ItemStack(entry.getKey()), false);
                LOGGER.info("LambDynamicLights: {} glows {}", BuiltInRegistries.ITEM.getKey(entry.getKey()), luminance);
                require(luminance == entry.getValue(), entry.getKey() + " glows " + luminance + ", expected " + entry.getValue());
            }
            Object entities = ldl.getClass().getMethod("entityLightSourceManager").invoke(ldl);
            var entityLuminance = Class.forName("dev.lambdaurora.lambdynlights.api.entity.EntityLightSourceManager")
                    .getMethod("getLuminance", Entity.class);
            int meteor = (int) entityLuminance.invoke(entities, GCEntityTypes.FALLING_METEOR.create(client.level));
            LOGGER.info("LambDynamicLights: falling meteor glows {}", meteor);
            require(meteor == 15, "falling meteor glows " + meteor);
        } catch (ReflectiveOperationException e) {
            require(false, e.toString());
        }
        return true;
    }
}
