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

import dev.galacticraft.mod.content.GCBlocks;
import dev.galacticraft.mod.content.GCEntityTypes;
import dev.galacticraft.mod.content.block.special.SlimelingEggBlock;
import dev.galacticraft.mod.content.entity.mars.SlimelingEntity;
import dev.galacticraft.mod.content.item.GCItems;
import dev.galacticraft.mod.world.dimension.GCDimensions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public final class SlimelingTestSuite implements GalacticraftGameTest {
    private static final BlockPos EGG = new BlockPos(2, 2, 2);
    private static final BlockPos CONTROL_EGG = new BlockPos(5, 2, 5);

    @GameTest(template = EMPTY_STRUCTURE, timeoutTicks = 100)
    public void crackedEggHatchesIntoOwnedSlimeling(GameTestHelper context) {
        floor(context);
        context.setBlock(EGG, GCBlocks.BLUE_SLIMELING_EGG);
        context.setBlock(CONTROL_EGG, GCBlocks.RED_SLIMELING_EGG);
        ServerPlayer player = makeSurvivalServerPlayer(context);
        BlockPos pos = context.absolutePos(EGG);
        // A hatchling follows its owner, teleporting to one far away; keep the owner beside the nest.
        player.moveTo(context.absoluteVec(Vec3.atBottomCenterOf(EGG.offset(1, 0, 0))));

        if (!SlimelingEggBlock.crack(context.getLevel(), pos, context.getBlockState(EGG), player, 0)
                || !context.getBlockState(EGG).getValue(SlimelingEggBlock.CRACKED)) {
            context.fail("Cracking the egg did not mark it cracked");
            return;
        }
        runAt(context, 60, () -> {
            if (!context.getBlockState(EGG).isAir()) {
                context.fail("A cracked egg never hatched");
                return;
            }
            if (!context.getBlockState(CONTROL_EGG).is(GCBlocks.RED_SLIMELING_EGG)) {
                context.fail("An uncracked egg hatched on its own (control)");
                return;
            }
            List<SlimelingEntity> hatched = slimelings(context);
            if (hatched.size() != 1) {
                context.fail("Expected one hatched Slimeling, found " + hatched.size());
                return;
            }
            SlimelingEntity slimeling = hatched.getFirst();
            if (!slimeling.isTame() || !slimeling.isOwnedBy(player)) {
                context.fail("The hatchling is not tamed to the player who cracked the egg");
            } else if (slimeling.getColor() != SlimelingEntity.BLUE) {
                context.fail("A blue egg hatched a Slimeling of color " + Integer.toHexString(slimeling.getColor()));
            } else if (!player.getGameProfile().getName().equals(slimeling.getOwnerName())) {
                context.fail("The hatchling does not show its owner's name");
            } else {
                context.succeed();
            }
        });
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void slimeBallsTameAWildSlimeling(GameTestHelper context) {
        floor(context);
        SlimelingEntity wild = spawn(context);
        ServerPlayer player = makeSurvivalServerPlayer(context);

        // Control: anything but a slime ball never tames, however often it is offered.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.STICK, 64));
        for (int i = 0; i < 64; i++) wild.mobInteract(player, InteractionHand.MAIN_HAND);
        if (wild.isTame()) {
            context.fail("A stick tamed a Slimeling (control)");
            return;
        }

        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.SLIME_BALL, 64));
        int offered = 0;
        while (!wild.isTame() && offered < 64) {
            wild.mobInteract(player, InteractionHand.MAIN_HAND);
            offered++;
        }
        if (!wild.isTame()) {
            context.fail("64 slime balls never tamed a Slimeling (1 in 3 each)");
        } else if (player.getMainHandItem().getCount() != 64 - offered) {
            context.fail("Each offered slime ball should be eaten: " + offered + " offered, " + player.getMainHandItem().getCount() + " left");
        } else if (!wild.isOwnedBy(player) || !wild.isOrderedToSit()) {
            context.fail("A newly tamed Slimeling should belong to the player and sit");
        } else if (wild.getHealth() < 20.0F) {
            context.fail("Taming should raise the Slimeling to tamed health, got " + wild.getHealth());
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void feedingGatesOneUpgradeAndOnlyForTheOwner(GameTestHelper context) {
        floor(context);
        ServerPlayer owner = makeSurvivalServerPlayer(context);
        ServerPlayer stranger = makeSurvivalServerPlayer(context);
        SlimelingEntity slimeling = spawn(context);
        slimeling.tame(owner);
        owner.moveTo(slimeling.position());
        stranger.moveTo(slimeling.position());
        float base = slimeling.getAttackPower();

        slimeling.handleAction(owner, SlimelingEntity.ACTION_STRENGTHEN, "");
        if (slimeling.getAttackPower() != base) {
            context.fail("An unfed Slimeling was strengthened");
            return;
        }

        Item food = slimeling.getFavoriteFood();
        stranger.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(food, 4));
        slimeling.mobInteract(stranger, InteractionHand.MAIN_HAND);
        slimeling.handleAction(stranger, SlimelingEntity.ACTION_STRENGTHEN, "");
        if (stranger.getMainHandItem().getCount() != 4) {
            context.fail("A Slimeling ate food from a player who doesn't own it");
            return;
        }
        if (slimeling.getAttackPower() != base) {
            context.fail("A stranger strengthened someone else's Slimeling");
            return;
        }

        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(food, 4));
        slimeling.mobInteract(owner, InteractionHand.MAIN_HAND);
        if (owner.getMainHandItem().getCount() != 3) {
            context.fail("Feeding the favorite food should use one item, left " + owner.getMainHandItem().getCount());
            return;
        }
        slimeling.handleAction(owner, SlimelingEntity.ACTION_STRENGTHEN, "");
        float fed = slimeling.getAttackPower();
        slimeling.handleAction(owner, SlimelingEntity.ACTION_STRENGTHEN, "");
        if (Math.abs(fed - (base + 0.1F)) > 1.0E-4F) {
            context.fail("One feeding should strengthen by 0.1: " + base + " -> " + fed);
        } else if (slimeling.getAttackPower() != fed) {
            context.fail("One feeding paid for two upgrades");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void removingTheBagSpillsItsContents(GameTestHelper context) {
        floor(context);
        SlimelingEntity slimeling = spawn(context);
        SlimelingEntity.SlimelingInventory inventory = slimeling.getInventory();

        if (inventory.canPlaceItem(1, new ItemStack(Items.DIAMOND))) {
            context.fail("Storage slots accept items without a bag");
            return;
        }
        inventory.setItem(SlimelingEntity.SlimelingInventory.BAG_SLOT, new ItemStack(GCItems.SLIMELING_INVENTORY_BAG));
        inventory.setItem(1, new ItemStack(Items.DIAMOND, 5));
        if (!slimeling.hasBag() || !inventory.getItem(1).is(Items.DIAMOND)) {
            context.fail("A bagged Slimeling did not keep the stored diamonds (control)");
            return;
        }
        if (!droppedDiamonds(context).isEmpty()) {
            context.fail("Diamonds spilled while the bag was still on (control)");
            return;
        }

        inventory.setItem(SlimelingEntity.SlimelingInventory.BAG_SLOT, ItemStack.EMPTY);
        int spilled = droppedDiamonds(context).stream().mapToInt(e -> e.getItem().getCount()).sum();
        if (slimeling.hasBag()) {
            context.fail("The Slimeling still reports a bag after it was taken off");
        } else if (!inventory.getItem(1).isEmpty()) {
            context.fail("Storage kept its items after the bag was removed");
        } else if (spilled != 5) {
            context.fail("Expected 5 diamonds to spill, found " + spilled);
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void silkTouchDeshPickaxeTurnsSticky(GameTestHelper context) {
        ServerPlayer player = makeSurvivalServerPlayer(context);

        context.setBlock(EGG, GCBlocks.YELLOW_SLIMELING_EGG);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(GCItems.DESH_PICKAXE));
        player.gameMode.destroyBlock(context.absolutePos(EGG));
        if (!player.getMainHandItem().is(GCItems.DESH_PICKAXE)) {
            context.fail("A plain Desh Pickaxe changed when breaking an egg (control)");
            return;
        }

        context.setBlock(EGG, GCBlocks.YELLOW_SLIMELING_EGG);
        ItemStack silk = new ItemStack(GCItems.DESH_PICKAXE);
        silk.enchant(context.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, silk);
        if (!player.gameMode.destroyBlock(context.absolutePos(EGG))) {
            context.fail("The silk-touch Desh Pickaxe could not break the egg");
        } else if (!player.getMainHandItem().is(GCItems.STICKY_DESH_PICKAXE)) {
            context.fail("Breaking an egg with a silk-touch Desh Pickaxe left " + player.getMainHandItem());
        } else if (!player.getMainHandItem().getEnchantments().keySet().iterator().hasNext()) {
            context.fail("The Sticky Desh Pickaxe lost the pickaxe's enchantments");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void bredColorsMixLikePaint(GameTestHelper context) {
        int purple = SlimelingEntity.mixColors(SlimelingEntity.RED, SlimelingEntity.BLUE);
        int green = SlimelingEntity.mixColors(SlimelingEntity.BLUE, SlimelingEntity.YELLOW);
        if (purple != 0xFF00FF) {
            context.fail("Red + blue should mix to magenta, got " + Integer.toHexString(purple));
        } else if ((green >> 8 & 255) != 255 || (green >> 16 & 255) != 0) {
            context.fail("Blue + yellow should mix to a green, got " + Integer.toHexString(green));
        } else if (SlimelingEntity.mixColors(SlimelingEntity.RED, SlimelingEntity.RED) != SlimelingEntity.RED) {
            context.fail("A color mixed with itself should not change");
        } else {
            context.succeed();
        }
    }

    @GameTest(template = EMPTY_STRUCTURE)
    public void jumpsLikeLegacyOnEveryPlanet(GameTestHelper context) {
        var server = context.getLevel().getServer();
        double earth = jumpSpeed(context.getLevel());
        double moon = jumpSpeed(server.getLevel(GCDimensions.MOON));
        double mars = jumpSpeed(server.getLevel(GCDimensions.MARS));
        context.assertTrue(Math.abs(earth - 0.48) < 1.0E-3, "Earth jump should be 0.48, got " + earth);
        context.assertTrue(Math.abs(moon - 0.28) < 1.0E-3, "Moon jump should bottom out at 0.28, got " + moon);
        context.assertTrue(Math.abs(mars - 0.48 * Math.sqrt(0.38)) < 1.0E-3, "Mars jump should shrink with gravity, got " + mars);
        context.succeed();
    }

    private static double jumpSpeed(ServerLevel level) {
        SlimelingEntity slimeling = GCEntityTypes.SLIMELING.create(level);
        slimeling.setPos(0.5, level.getMaxBuildHeight() - 8, 0.5);
        slimeling.jumpFromGround();
        return slimeling.getDeltaMovement().y;
    }

    private static void floor(GameTestHelper context) {
        for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) context.setBlock(x, 1, z, Blocks.STONE);
    }

    private static SlimelingEntity spawn(GameTestHelper context) {
        SlimelingEntity slimeling = context.spawn(GCEntityTypes.SLIMELING, new BlockPos(3, 2, 3));
        slimeling.setNoAi(true);
        return slimeling;
    }

    private static List<SlimelingEntity> slimelings(GameTestHelper context) {
        return context.getLevel().getEntitiesOfClass(SlimelingEntity.class, bounds(context));
    }

    private static List<ItemEntity> droppedDiamonds(GameTestHelper context) {
        return context.getLevel().getEntitiesOfClass(ItemEntity.class, bounds(context), e -> e.getItem().is(Items.DIAMOND));
    }

    private static AABB bounds(GameTestHelper context) {
        return new AABB(context.absolutePos(BlockPos.ZERO)).expandTowards(8, 8, 8);
    }
}
