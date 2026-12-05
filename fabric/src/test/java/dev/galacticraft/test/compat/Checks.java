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

import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class Checks {
    public static final Logger LOGGER = LoggerFactory.getLogger("CompatServerTest");
    private static final List<String> FAILURES = new ArrayList<>();
    private static final List<Step> PENDING = new ArrayList<>();
    private static boolean done;

    private record Step(int dueTick, Consumer<MinecraftServer> action) {}

    private Checks() {}

    public static void require(boolean valid, String message) {
        if (!valid) FAILURES.add(message);
    }

    public static void later(MinecraftServer server, int ticks, Consumer<MinecraftServer> action) {
        PENDING.add(new Step(server.getTickCount() + ticks, action));
    }

    public static void start(String target, MinecraftServer server, Consumer<MinecraftServer> check) {
        LOGGER.info("Running compat check {}", target);
        run(server, check);
        tick(target, server);
    }

    public static void tick(String target, MinecraftServer server) {
        if (done) return;
        for (Step step : List.copyOf(PENDING)) {
            if (step.dueTick() > server.getTickCount()) continue;
            PENDING.remove(step);
            run(server, step.action());
        }
        if (!PENDING.isEmpty()) return;
        done = true;
        if (FAILURES.isEmpty()) LOGGER.info("COMPAT SERVER CHECK PASSED: {}", target);
        else LOGGER.error("COMPAT SERVER CHECK FAILED: {} {}", target, FAILURES);
        server.halt(false);
    }

    public static boolean passed() {
        return done && FAILURES.isEmpty();
    }

    private static void run(MinecraftServer server, Consumer<MinecraftServer> action) {
        try {
            action.accept(server);
        } catch (Throwable t) {
            LOGGER.error("Compat check threw", t);
            FAILURES.add(t.toString());
        }
    }
}
