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

package dev.galacticraft.mod.gametest;

import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.Galacticraft;
import dev.galacticraft.mod.config.ConfigImpl;
import dev.galacticraft.mod.content.TelescopeTravelGate;
import dev.galacticraft.mod.content.advancements.GCTriggers;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class TelescopeTravelGateGameTest implements GalacticraftGameTest {
    private static final ResourceLocation MARS = Constant.id("mars");
    private static final ResourceLocation EARTH = Constant.id("earth");

    @GameTest(template = EMPTY_STRUCTURE)
    public void offByDefaultNothingIsLocked(GameTestHelper context) {
        context.assertFalse(Galacticraft.CONFIG.telescopeRequiredForTravel(), "the telescope travel rule must default to off");
        ServerPlayer player = makeSurvivalServerPlayer(context);
        context.assertTrue(TelescopeTravelGate.allows(player, MARS), "with the rule off, an unobserved Mars must be reachable");
        context.succeed();
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void whenEnabledBodiesUnlockByObservation(GameTestHelper context) {
        ConfigImpl config = (ConfigImpl) Galacticraft.CONFIG;
        config.setTelescopeRequiredForTravel(true);
        try {
            ServerPlayer player = makeSurvivalServerPlayer(context);
            context.assertFalse(TelescopeTravelGate.allows(player, MARS), "with the rule on, an unobserved Mars must be locked");
            context.assertTrue(TelescopeTravelGate.allows(player, EARTH), "Earth is never locked: there is always a way home");
            GCTriggers.OBSERVE_CELESTIAL_BODY.trigger(player, MARS);
            context.assertTrue(TelescopeTravelGate.allows(player, MARS), "observing Mars must unlock it");
            ServerPlayer creative = context.makeMockServerPlayerInLevel();
            context.assertTrue(TelescopeTravelGate.allows(creative, Constant.id("jupiter")), "creative players are exempt");
        } finally {
            config.setTelescopeRequiredForTravel(false);
        }
        context.succeed();
    }
}
