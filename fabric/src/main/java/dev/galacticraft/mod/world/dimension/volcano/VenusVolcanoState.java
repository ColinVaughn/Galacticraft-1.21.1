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

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class VenusVolcanoState extends SavedData {
    public static final String ID = "galacticraft_venus_volcanoes";

    final Long2ObjectOpenHashMap<VolcanoEruption> eruptions = new Long2ObjectOpenHashMap<>();

    public VolcanoEruption get(long siteId) {
        return this.eruptions.get(siteId);
    }

    @Override
    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        ListTag list = new ListTag();
        for (VolcanoEruption eruption : this.eruptions.values()) {
            list.add(eruption.save());
        }
        tag.put("volcanoes", list);
        return tag;
    }

    public static VenusVolcanoState load(CompoundTag tag, HolderLookup.Provider registries) {
        VenusVolcanoState state = new VenusVolcanoState();
        for (Tag entry : tag.getList("volcanoes", Tag.TAG_COMPOUND)) {
            VolcanoEruption eruption = VolcanoEruption.load((CompoundTag) entry);
            state.eruptions.put(eruption.siteId, eruption);
        }
        return state;
    }

    public static VenusVolcanoState get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(VenusVolcanoState::new, VenusVolcanoState::load, null), ID);
    }
}
