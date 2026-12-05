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
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import static dev.galacticraft.test.compat.client.ClientScenarios.LOGGER;
import static dev.galacticraft.test.compat.client.ClientScenarios.require;

/** For NeoForge with Create; vanilla classes only, so blocks are looked up by id. */
final class KineticGeneratorScenario implements ClientScenario {
    private static final int GROUND = -60;

    @Override
    public boolean tick(Minecraft client, int ticks) {
        var server = client.getSingleplayerServer();
        BlockPos generator = new BlockPos(0, GROUND, 3);
        if (ticks == 20) {
            server.execute(() -> {
                var level = server.overworld();
                var player = server.getPlayerList().getPlayers().getFirst();
                player.teleportTo(level, 0.5, GROUND, 0.5, 0, 20);
                var generatorBlock = BuiltInRegistries.BLOCK.get(Constant.id("kinetic_generator"));
                var motorBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "creative_motor"));
                level.setBlockAndUpdate(generator, generatorBlock.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.X));
                level.setBlockAndUpdate(generator.west(), motorBlock.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.EAST));
            });
        }
        if (ticks == 100) {
            var state = client.level.getBlockState(generator);
            require(!state.is(Blocks.AIR), "The generator did not reach the client");
            var be = client.level.getBlockEntity(generator);
            require(be != null, "The generator has no block entity on the client");
            if (be != null) {
                var renderer = client.getBlockEntityRenderDispatcher().getRenderer(be);
                LOGGER.info("Kinetic Generator: client state {}, renderer {}", state, renderer == null ? null : renderer.getClass().getName());
                require(renderer != null, "The generator's shaft has no renderer");
            }
            Screenshot.grab(client.gameDirectory, "kinetic-generator.png", client.getMainRenderTarget(), message -> {});
        }
        return ticks >= 110;
    }
}
