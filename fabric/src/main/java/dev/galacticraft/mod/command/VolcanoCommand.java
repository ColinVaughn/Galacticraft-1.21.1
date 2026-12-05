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

package dev.galacticraft.mod.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import dev.galacticraft.mod.world.dimension.volcano.VenusVolcanoManager;
import dev.galacticraft.mod.world.dimension.volcano.VenusVolcanoState;
import dev.galacticraft.mod.world.dimension.volcano.VolcanoEruption;
import dev.galacticraft.mod.world.dimension.volcano.VolcanoPhase;
import dev.galacticraft.mod.world.gen.volcano.VolcanoField;
import dev.galacticraft.mod.world.gen.volcano.VolcanoSite;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

public final class VolcanoCommand {
    private VolcanoCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("volcano")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("locate").executes(VolcanoCommand::locate))
                .then(Commands.literal("status").executes(VolcanoCommand::status))
                .then(Commands.literal("unrest").executes(ctx -> force(ctx, VolcanoPhase.UNREST)))
                .then(Commands.literal("erupt").executes(ctx -> force(ctx, VolcanoPhase.ERUPTING)))
                .then(Commands.literal("wane").executes(ctx -> force(ctx, VolcanoPhase.WANING)))
                .then(Commands.literal("calm").executes(ctx -> force(ctx, VolcanoPhase.DORMANT))));
    }

    private static ServerLevel requireVenus(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = ctx.getSource().getLevel();
        if (!VenusVolcanoManager.isVenus(level)) {
            ctx.getSource().sendFailure(Component.literal("Volcanoes only erupt on Venus."));
            return null;
        }
        return level;
    }

    private static int locate(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = requireVenus(ctx);
        if (level == null) return 0;
        Vec3 at = ctx.getSource().getPosition();
        VolcanoSite site = VenusVolcanoManager.nearest(VolcanoField.forLevel(level), at, 6000);
        if (site == null) {
            ctx.getSource().sendFailure(Component.literal("No volcano within 6000 blocks."));
            return 0;
        }
        int distance = (int) Math.hypot(site.cx - at.x, site.cz - at.z);
        ctx.getSource().sendSuccess(() -> Component.literal(String.format("Nearest volcano: %s at %d %d %d (%d blocks away, %d wide).",
                site.kind.name().toLowerCase(java.util.Locale.ROOT), site.ventPos().getX(), site.ventPos().getY(),
                site.ventPos().getZ(), distance, (int) (site.radius * 2))), false);
        return 1;
    }

    private static int status(CommandContext<CommandSourceStack> ctx) {
        ServerLevel level = requireVenus(ctx);
        if (level == null) return 0;
        Vec3 at = ctx.getSource().getPosition();
        VolcanoSite site = VenusVolcanoManager.nearest(VolcanoField.forLevel(level), at, VenusVolcanoManager.ACTIVE_RANGE);
        if (site == null) {
            ctx.getSource().sendFailure(Component.literal("No volcano is close enough to be active."));
            return 0;
        }
        VolcanoEruption eruption = VenusVolcanoState.get(level).get(site.id);
        if (eruption == null) {
            ctx.getSource().sendSuccess(() -> Component.literal(site + ": not simulated yet."), false);
            return 1;
        }
        ctx.getSource().sendSuccess(() -> Component.literal(String.format("%s: %s, intensity %.2f, next change in %ds, %d lava blocks still cooling.",
                site, eruption.phase(), eruption.intensity(), eruption.ticksLeft() / 20, eruption.pendingLava())), false);
        return 1;
    }

    private static int force(CommandContext<CommandSourceStack> ctx, VolcanoPhase phase) {
        ServerLevel level = requireVenus(ctx);
        if (level == null) return 0;
        VolcanoSite site = VenusVolcanoManager.force(level, ctx.getSource().getPosition(), phase);
        if (site == null) {
            ctx.getSource().sendFailure(Component.literal("No volcano within " + (int) VenusVolcanoManager.ACTIVE_RANGE + " blocks."));
            return 0;
        }
        ctx.getSource().sendSuccess(() -> Component.literal(site + " is now " + phase.name().toLowerCase(java.util.Locale.ROOT) + "."), true);
        return 1;
    }
}
