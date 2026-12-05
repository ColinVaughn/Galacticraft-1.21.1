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

package dev.galacticraft.mod.content.advancements;

import dev.galacticraft.mod.Constant.Triggers;
import dev.galacticraft.mod.content.GCRegistry;
import dev.galacticraft.mod.content.advancements.critereon.CreateSpaceStationTrigger;
import dev.galacticraft.mod.content.advancements.critereon.FindMoonBossTrigger;
import dev.galacticraft.mod.content.advancements.critereon.LaunchRocketTrigger;
import dev.galacticraft.mod.content.advancements.critereon.LeaveRocketDuringCountdownTrigger;
import dev.galacticraft.mod.content.advancements.critereon.SafeLandingTrigger;
import dev.galacticraft.mod.content.advancements.critereon.UnlockSchematicTrigger;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;

public class GCTriggers {
    public static final GCRegistry<CriterionTrigger<?>> TRIGGERS = new GCRegistry<>(BuiltInRegistries.TRIGGER_TYPES);
    public static final LeaveRocketDuringCountdownTrigger LEAVE_ROCKET_DURING_COUNTDOWN = TRIGGERS.register(Triggers.LEAVE_ROCKET_DURING_COUNTDOWN, new LeaveRocketDuringCountdownTrigger());
    public static final LaunchRocketTrigger LAUNCH_ROCKET = TRIGGERS.register(Triggers.ROCKET_LAUNCH, new LaunchRocketTrigger());
    public static final SafeLandingTrigger SAFE_LANDING = TRIGGERS.register(Triggers.SAFE_LANDING, new SafeLandingTrigger());
    public static final FindMoonBossTrigger FIND_MOON_BOSS = TRIGGERS.register(Triggers.FIND_MOON_BOSS, new FindMoonBossTrigger());
    public static final CreateSpaceStationTrigger CREATE_SPACE_STATION = TRIGGERS.register(Triggers.CREATE_SPACE_STATION, new CreateSpaceStationTrigger());
    public static final dev.galacticraft.mod.content.advancements.critereon.ObserveCelestialBodyTrigger OBSERVE_CELESTIAL_BODY = TRIGGERS.register(Triggers.OBSERVE_CELESTIAL_BODY, new dev.galacticraft.mod.content.advancements.critereon.ObserveCelestialBodyTrigger());
    public static final UnlockSchematicTrigger UNLOCK_SCHEMATIC = TRIGGERS.register(Triggers.UNLOCK_SCHEMATIC, new UnlockSchematicTrigger());

    public static void register() {
    }
}
