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

package dev.galacticraft.mod.compat;

import dev.galacticraft.test.compat.Checks;
import dev.galacticraft.test.compat.LootrCheck;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;

import java.util.function.Consumer;

/** Run with {@code -P<mod>Runtime -PcompatServerTest=<mod>} on :fabric:runServer; exits 0 on a pass, 1 otherwise. */
public final class CompatServerTestFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        String target = System.getProperty("galacticraft.compat.server-test");
        if (target == null) return;
        ServerLifecycleEvents.SERVER_STARTED.register(server -> Checks.start(target, server, check(target)));
        ServerTickEvents.END_SERVER_TICK.register(server -> Checks.tick(target, server));
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> Thread.ofPlatform().name("compat-test-exit")
                .start(() -> System.exit(Checks.passed() ? 0 : 1)));
    }

    private static Consumer<MinecraftServer> check(String target) {
        return switch (target) {
            case "lootr" -> LootrCheck::check;
            case "refinedstorage" -> dev.galacticraft.test.compat.RefinedStorageCheck::check;
            case "farmersdelight" -> dev.galacticraft.test.compat.FarmersDelightCheck::check;
            case "sable" -> dev.galacticraft.test.compat.SableCheck::check;
            case "voicechat" -> dev.galacticraft.test.compat.VoicechatCheck::check;
            default -> s -> Checks.require(false, "No Fabric compat check named " + target);
        };
    }
}
