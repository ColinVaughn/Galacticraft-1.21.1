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

package dev.galacticraft.mod.compat.voicechat;

import dev.galacticraft.mod.tag.GCItemTags;
import dev.galacticraft.mod.world.atmosphere.VibrationAcoustics;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Kept free of voice chat classes so it can be tested without the mod. */
public final class VoiceRouting {
    public static final double CONTACT_DISTANCE = 1.5;
    public static final double RADIO_RANGE = 512.0;

    public enum Route {
        DIRECT,
        RADIO,
        BLOCKED
    }

    private VoiceRouting() {}

    public static Route route(Level level, Vec3 speaker, Vec3 listener, double voiceDistance, boolean whispering,
                              boolean speakerRadio, boolean listenerRadio) {
        double distance = speaker.distanceTo(listener);
        float air = Math.min(1.0F, VibrationAcoustics.rangeMultiplier(level, BlockPos.containing(speaker), BlockPos.containing(listener)));
        if (distance <= voiceDistance * air || distance <= CONTACT_DISTANCE) return Route.DIRECT;
        if (!whispering && speakerRadio && listenerRadio && distance <= RADIO_RANGE) return Route.RADIO;
        return Route.BLOCKED;
    }

    public static boolean hasRadio(LivingEntity entity) {
        Container accessories = entity.galacticraft$getAccessories();
        for (int i = 0; i < accessories.getContainerSize(); i++) {
            if (accessories.getItem(i).is(GCItemTags.FREQUENCY_MODULES)) return true;
        }
        return false;
    }
}
