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

package dev.galacticraft.mod.content;

import dev.galacticraft.mod.Constant;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

public final class TelescopeObservations {
    public static final List<String> BODIES = List.of("moon", "venus", "mars", "mercury", "jupiter", "asteroid", "earth");
    /** Earth can only be seen from elsewhere, so the survey leaves it as a bonus. */
    public static final List<String> SURVEY = List.of("moon", "venus", "mars", "mercury", "jupiter", "asteroid");

    private TelescopeObservations() {
    }

    public static ResourceLocation body(String name) {
        return Constant.id(name);
    }

    /** Galacticraft saves its advancements under the vanilla namespace, in a galacticraft/ folder. */
    public static ResourceLocation advancement(String name) {
        return ResourceLocation.withDefaultNamespace(Constant.MOD_ID + "/observe_" + name);
    }

    public static boolean observable(ResourceLocation body) {
        return body.getNamespace().equals(Constant.MOD_ID) && BODIES.contains(body.getPath());
    }

    public static List<ResourceLocation> observed(ServerPlayer player) {
        List<ResourceLocation> out = new ArrayList<>();
        for (String name : BODIES) {
            AdvancementHolder holder = player.server.getAdvancements().get(advancement(name));
            if (holder != null && player.getAdvancements().getOrStartProgress(holder).isDone()) out.add(body(name));
        }
        return out;
    }
}
