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

package dev.galacticraft.test.compat;

import dev.galacticraft.mod.Constant;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

import java.util.Map;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

/** Vanilla classes only, so it runs on both loaders. */
public final class FarmersDelightCheck {
    public static final Map<String, String> RECIPES = Map.of(
            "compat/farmersdelight/cutting_moon_cheese_wheel", "farmersdelight:cutting",
            "compat/farmersdelight/cooking_burger_bun", "farmersdelight:cooking",
            "compat/farmersdelight/ground_beef_from_minced_beef", "minecraft:crafting",
            "compat/farmersdelight/beef_patty_from_campfire_cooking", "minecraft:campfire_cooking");

    private FarmersDelightCheck() {}

    public static void check(MinecraftServer server) {
        for (var entry : RECIPES.entrySet()) {
            ResourceLocation id = Constant.id(entry.getKey());
            var holder = server.getRecipeManager().byKey(id).orElse(null);
            require(holder != null, id + " did not load");
            if (holder == null) continue;
            String type = String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType()));
            LOGGER.info("Farmer's Delight: {} is a {} making {}", id, type, holder.value().getResultItem(server.registryAccess()));
            require(type.equals(entry.getValue()), id + " is a " + type + ", expected " + entry.getValue());
        }
    }
}
