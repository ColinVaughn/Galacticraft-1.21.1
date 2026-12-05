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

package dev.galacticraft.mod.world.dimension.volcano;

import dev.galacticraft.mod.world.gen.volcano.VolcanoKind;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VolcanoEruptionTest {
    @Test
    void theCycleWarnsBeforeItErupts() {
        RandomSource random = RandomSource.create(4L);
        VolcanoEruption eruption = VolcanoEruption.fresh(1L, VolcanoKind.STRATO, random, 0.01F);
        List<VolcanoPhase> seen = new ArrayList<>();
        seen.add(eruption.phase());
        float maxIntensity = 0.0F;
        for (int tick = 0; tick < 40000 && seen.size() < 5; tick++) {
            if (eruption.tick(random, 0.01F)) seen.add(eruption.phase());
            float intensity = eruption.intensity();
            assertTrue(intensity >= 0.0F && intensity <= 1.0F, "intensity " + intensity);
            maxIntensity = Math.max(maxIntensity, intensity);
        }
        assertEquals(List.of(VolcanoPhase.DORMANT, VolcanoPhase.UNREST, VolcanoPhase.ERUPTING, VolcanoPhase.WANING, VolcanoPhase.DORMANT), seen);
        assertTrue(maxIntensity > 0.6F, "an eruption should get violent, peaked at " + maxIntensity);
    }

    @Test
    void unrestGivesAtLeastTwoMinutesOfWarning() {
        RandomSource random = RandomSource.create(9L);
        VolcanoEruption eruption = new VolcanoEruption(2L, VolcanoKind.SHIELD);
        eruption.force(VolcanoPhase.UNREST, random, 1.0F);
        assertTrue(eruption.ticksLeft() >= 2400);
    }

    @Test
    void stateSurvivesSaving() {
        RandomSource random = RandomSource.create(2L);
        VolcanoEruption eruption = new VolcanoEruption(-77L, VolcanoKind.SHIELD);
        eruption.force(VolcanoPhase.ERUPTING, random, 1.0F);
        for (int i = 0; i < 123; i++) eruption.tick(random, 1.0F);
        eruption.channelProgress[1] = 17;
        eruption.lava.add(42L);
        VolcanoEruption loaded = VolcanoEruption.load(eruption.save());
        assertEquals(eruption.siteId, loaded.siteId);
        assertEquals(eruption.kind, loaded.kind);
        assertEquals(eruption.phase(), loaded.phase());
        assertEquals(eruption.ticksLeft(), loaded.ticksLeft());
        assertEquals(eruption.intensity(), loaded.intensity(), 1.0E-6);
        assertEquals(17, loaded.channelProgress[1]);
        assertEquals(1, loaded.pendingLava());
    }
}
