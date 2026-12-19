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

package dev.galacticraft.mod.screen;

import com.mojang.datafixers.util.Pair;
import dev.galacticraft.mod.Constant;
import dev.galacticraft.mod.content.GCAccessorySlots;
import dev.galacticraft.mod.screen.slot.AccessorySlot;
import dev.galacticraft.mod.tag.GCEntityTypeTags;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.ticks.ContainerSingleItem;
import org.jetbrains.annotations.Nullable;

public class GCPetInventoryMenu extends AbstractContainerMenu {
    public final Container inventory;

    public final Player player;

    /** Null only on a client that cannot see the pet; the screen then closes itself. */
    public final @Nullable TamableAnimal animal;

    private final Container armorContainer = new ContainerSingleItem(){

        @Override
        public ItemStack getTheItem() {
            return GCPetInventoryMenu.this.animal == null ? ItemStack.EMPTY : GCPetInventoryMenu.this.animal.getBodyArmorItem();
        }

        @Override
        public void setTheItem(ItemStack itemStack) {
            if (GCPetInventoryMenu.this.animal != null) GCPetInventoryMenu.this.animal.setBodyArmorItem(itemStack);
        }

        @Override
        public void setChanged() {
        }

        @Override
        public boolean stillValid(Player player) {
            return GCPetInventoryMenu.this.stillValid(player);
        }
    };

    public final @Nullable Slot wolfArmorSlot;

    protected GCPetInventoryMenu(int syncId, Inventory playerInventory, int petId) {
        this(syncId, playerInventory, playerInventory.player,
                playerInventory.player.level().getEntity(petId) instanceof TamableAnimal pet ? pet : null);
    }

    public GCPetInventoryMenu(int syncId, Inventory playerInventory, Player player, @Nullable TamableAnimal animal) {
        super(GCMenuTypes.PET_INV_GC, syncId);

        this.player = player;
        this.animal = animal;
        this.inventory = animal != null ? animal.galacticraft$getGearInv() : new SimpleContainer(4);
        LivingEntity owner = animal != null ? animal : player;

        // Galacticraft inv
        for (int i = 0; i < 3; ++i) {
            this.addSlot(new AccessorySlot(inventory, owner, i, 80, (i + 1) * 18, GCAccessorySlots.SLOT_TAGS.get(i), GCAccessorySlots.SLOT_SPRITES.get(i)));
        }

        int i = GCAccessorySlots.THERMAL_ARMOR_SLOT_START + 1;
        this.addSlot(new AccessorySlot(inventory, owner, 3, 8, 18, GCAccessorySlots.SLOT_TAGS.get(i), GCAccessorySlots.SLOT_SPRITES.get(i)));

        // Player main inv
        for (int slotY = 0; slotY < 3; ++slotY) {
            for (int slotX = 0; slotX < 9; ++slotX) {
                this.addSlot(new Slot(playerInventory, slotX + (slotY + 1) * 9, 8 + slotX * 18, 84 + slotY * 18));
            }
        }

        // Player hotbar
        for (int slotY = 0; slotY < 9; ++slotY) {
            this.addSlot(new Slot(playerInventory, slotY, 8 + slotY * 18, 142));
        }

        // Without the pet, keep the slot anyway: the server may send one more slot than a non-wolf has.
        if (animal == null || animal instanceof Wolf) {
            this.wolfArmorSlot = this.addSlot(new Slot(this.armorContainer, 0, 8, 36) {
                private final Pair<ResourceLocation, ResourceLocation> background = Pair.of(InventoryMenu.BLOCK_ATLAS, Constant.SlotSprite.WOLF_ARMOR);

                @Override
                public boolean mayPlace(ItemStack itemStack) {
                    return itemStack.is(Items.WOLF_ARMOR);
                }

                @Override
                public boolean isActive() {
                    return animal instanceof Wolf wolf && wolf.canUseSlot(EquipmentSlot.BODY);
                }

                @Override
                public @Nullable Pair<ResourceLocation, ResourceLocation> getNoItemIcon() {
                    return this.background;
                }
            });
        } else {
            this.wolfArmorSlot = null;
        }
    }

    public static boolean canOpen(Player player, TamableAnimal animal) {
        return animal.isAlive() && animal.isTame() && animal.isOwnedBy(player)
                && animal.getType().is(GCEntityTypeTags.HAS_PET_INVENTORY) && player.canInteractWithEntity(animal, 4.0);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.animal != null && player.getUUID().equals(this.player.getUUID()) && player.canInteractWithEntity(this.animal, 4.0);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack stack = ItemStack.EMPTY;
        Slot slotFrom = this.slots.get(index);
        if (slotFrom.hasItem()) {
            ItemStack stackFrom = slotFrom.getItem();
            stack = stackFrom.copy();

            if (!this.moveToShiftClickTarget(stackFrom, index)) {
                return ItemStack.EMPTY;
            }

            slotFrom.onQuickCraft(stackFrom, stack);

            if (stackFrom.isEmpty()) {
                slotFrom.set(ItemStack.EMPTY);
            } else {
                slotFrom.setChanged();
            }

            if (stackFrom.getCount() == stack.getCount()) {
                return ItemStack.EMPTY;
            }

            slotFrom.onTake(player, stackFrom);
            if (index == 0) {
                player.drop(stackFrom, false);
            }
        }

        return stack;
    }

    /** False when the slot's stack has a target range and none of it fit there. */
    private boolean moveToShiftClickTarget(ItemStack stackFrom, int index) {
        // Index of Indexes :)
        // 0-1 (2): GC, oxygen mask/gear slots;
        // 2 (1): GC, oxygen tank slots;
        // 3 (1): GC, thermal armor slot;
        // 4-30 (27): MC, non-hotbar inventory slots;
        // 31-39 (9): MC, hotbar slots;
        // 40 (1): GC, wolf armor slot.
        if (index < 4 || index == 40) {
            if (!this.moveItemStackTo(stackFrom, 31, 40, false) &&
                !this.moveItemStackTo(stackFrom, 4, 31, false)) {
                return false;
            }
        } else if (index < 31) {
            if (!this.moveItemStackTo(stackFrom, 0, 4, false) &&
                (this.wolfArmorSlot == null || !this.moveItemStackTo(stackFrom, 40, 41, false)) &&
                !this.moveItemStackTo(stackFrom, 31, 40, false)) {
                return false;
            }
        } else if (index < 40) {
            if (!this.moveItemStackTo(stackFrom, 0, 4, false) &&
                (this.wolfArmorSlot == null || !this.moveItemStackTo(stackFrom, 40, 41, false)) &&
                !this.moveItemStackTo(stackFrom, 4, 31, false)) {
                return false;
            }
        }
        return true;
    }
}
