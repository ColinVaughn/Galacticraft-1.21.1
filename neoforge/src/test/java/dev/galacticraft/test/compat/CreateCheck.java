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
import dev.galacticraft.mod.content.GCBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

import static dev.galacticraft.test.compat.Checks.LOGGER;
import static dev.galacticraft.test.compat.Checks.require;

final class CreateCheck {
    private CreateCheck() {}

    static void check(MinecraftServer server) {
        var recipes = server.getRecipeManager();
        for (String path : List.of("compacting/compressed_tin", "compacting/compressed_desh", "crushing/desh_ore", "crushing/fallen_meteor", "kinetic_generator")) {
            ResourceLocation id = Constant.id("compat/create/" + path);
            RecipeHolder<?> holder = recipes.byKey(id).orElse(null);
            require(holder != null, id + " did not load");
            if (holder == null) continue;
            ResourceLocation type = BuiltInRegistries.RECIPE_TYPE.getKey(holder.value().getType());
            ItemStack result = holder.value().getResultItem(server.registryAccess());
            LOGGER.info("Create: {} is a {} making {}", id, type, result);
            require(type != null && (type.getNamespace().equals("create") || path.equals("kinetic_generator")), id + " is not a Create recipe (" + type + ")");
        }

        ItemStack moonTin = new ItemStack(BuiltInRegistries.ITEM.get(Constant.id("moon_tin_ore")));
        long crushers = recipes.getRecipes().stream()
                .filter(r -> "create:crushing".equals(String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(r.value().getType()))))
                .filter(r -> r.value().getIngredients().stream().anyMatch(i -> i.test(moonTin)))
                .count();
        LOGGER.info("Create: {} crushing recipe(s) take Moon tin ore", crushers);
        require(crushers > 0, "Create cannot crush Moon tin ore");

        var level = server.overworld();
        BlockPos storage = new BlockPos(0, 150, 0);
        level.setChunkForced(0, 0, true);
        Block motorBlock = BuiltInRegistries.BLOCK.get(ResourceLocation.fromNamespaceAndPath("create", "creative_motor"));
        Block generatorBlock = BuiltInRegistries.BLOCK.get(Constant.id("kinetic_generator"));
        require(generatorBlock != Blocks.AIR, "galacticraft:kinetic_generator is not registered");
        level.setBlockAndUpdate(storage, GCBlocks.ENERGY_STORAGE_MODULE.defaultBlockState());
        // Machines set up their input faces on their first tick, so wait for that before choosing one.
        Checks.later(server, 5, s -> {
            Direction input = null;
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                var face = level.getCapability(Capabilities.EnergyStorage.BLOCK, storage, direction);
                if (face != null && face.canReceive()) input = direction;
            }
            require(input != null, "The storage module takes energy on no side");
            if (input == null) return;
            BlockPos generator = storage.relative(input);
            BlockPos motor = generator.above();
            // A vertical shaft keeps the shaft ends away from the module.
            level.setBlockAndUpdate(generator, generatorBlock.defaultBlockState().setValue(BlockStateProperties.AXIS, Direction.Axis.Y));
            level.setBlockAndUpdate(motor, motorBlock.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.DOWN));
            LOGGER.info("Create: generator on the module's {} input face, motor above it", input);
            Checks.later(server, 100, s2 -> {
                var made = level.getCapability(Capabilities.EnergyStorage.BLOCK, generator, Direction.NORTH);
                var stored = level.getCapability(Capabilities.EnergyStorage.BLOCK, storage, null);
                int inStorage = stored == null ? -1 : stored.getEnergyStored();
                LOGGER.info("Create: after 100 ticks the generator holds {} FE and the storage module {} FE",
                        made == null ? -1 : made.getEnergyStored(), inStorage);
                require(made != null, "The generator exposes no energy on its side");
                require(level.getCapability(Capabilities.EnergyStorage.BLOCK, generator, Direction.UP) == null, "The shaft end exposes energy");
                require(inStorage > 0, "The turning generator charged nothing");
            });
        });
    }
}
