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

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.entity.vehicle.RocketEntity;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.content.item.OxygenTankItem;
import dev.galacticraft.mod.content.rocket.RocketPrefabs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.level.GameRules;

import java.util.List;

import static dev.galacticraft.test.compat.client.ClientScenarios.LOGGER;
import static dev.galacticraft.test.compat.client.ClientScenarios.require;

final class JadeScenario implements ClientScenario {
    private static final int GROUND = -60;
    private static final int PHASE_TICKS = 60;

    private record Target(String key, double x, List<String> expected) {}

    private final List<Target> targets = List.of(
            new Target("galacticraft:oxygen_sealer", 0.5, List.of("Status:", "sealed")),
            new Target("galacticraft:oxygen_bubble_distributor", 4.5, List.of("Status:", "Bubble:")),
            new Target("minecraft:wolf", 8.5, List.of("O₂ Tank 1:")),
            new Target("galacticraft:rocket", 12.5, List.of("Fuel:")));

    @Override
    public boolean tick(Minecraft client, int ticks) {
        var server = client.getSingleplayerServer();
        if (ticks == 1) {
            server.execute(() -> place(server.overworld()));
            return false;
        }
        int index = (ticks - 1) / PHASE_TICKS;
        int phase = (ticks - 1) % PHASE_TICKS;
        if (index >= this.targets.size()) return true;
        Target target = this.targets.get(index);
        if (phase == 1) {
            server.execute(() -> server.getPlayerList().getPlayers().getFirst().teleportTo(server.overworld(), target.x(), GROUND, 0.5, 0, 25));
        }
        if (phase == PHASE_TICKS - 2) {
            Screenshot.grab(client.gameDirectory, "jade-" + target.key().replace(':', '_') + ".png", client.getMainRenderTarget(), message -> {});
        }
        if (phase == PHASE_TICKS - 1) {
            String message = JadeTooltipRecorder.MESSAGES.getOrDefault(target.key(), "<no tooltip>");
            LOGGER.info("Jade tooltip for {}: {}", target.key(), message.replace('\n', '|'));
            for (String expected : target.expected()) {
                require(message.toLowerCase().contains(expected.toLowerCase()), target.key() + " is missing '" + expected + "'");
            }
        }
        return false;
    }

    private static void place(ServerLevel level) {
        level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
        level.setDayTime(6000);
        level.setBlock(new BlockPos(0, GROUND, 3), GCBlocks.OXYGEN_SEALER.defaultBlockState(), 3);
        level.setBlock(new BlockPos(4, GROUND, 3), GCBlocks.OXYGEN_BUBBLE_DISTRIBUTOR.defaultBlockState(), 3);
        // A wolf: only players and tamable animals carry oxygen tank slots.
        Wolf wolf = EntityType.WOLF.create(level);
        wolf.moveTo(8.5, GROUND, 3.5, 180, 0);
        wolf.setNoAi(true);
        wolf.galacticraft$getOxygenTanks().setItem(0, OxygenTankItem.getFullTank(GCItems.SMALL_OXYGEN_TANK));
        level.addFreshEntity(wolf);
        RocketEntity rocket = new RocketEntity(GCEntityTypes.ROCKET, level);
        rocket.setData(RocketPrefabs.TIER_1);
        rocket.moveTo(12.5, GROUND, 3.5, 0, 0);
        level.addFreshEntity(rocket);
    }
}
