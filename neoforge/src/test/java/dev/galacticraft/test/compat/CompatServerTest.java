package dev.galacticraft.test.compat;

import net.minecraft.server.MinecraftServer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.function.Consumer;

/**
 * Run with {@code -P<mod>Runtime -PcompatServerTest=<mod>} in dev, or the release jar via a plain server.
 * Exits 0 on a pass, 1 otherwise.
 */
@Mod("galacticraft_compat_test")
public final class CompatServerTest {
    public static final Logger LOGGER = Checks.LOGGER;

    public CompatServerTest() {
        String clientTarget = System.getProperty("galacticraft.compat.client-test");
        if (clientTarget != null) {
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.ServerChatEvent event) ->
                    dev.galacticraft.test.compat.client.ClientScenarios.leakedChat = event.getRawText());
            NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post event) ->
                    dev.galacticraft.test.compat.client.ClientScenarios.tick(net.minecraft.client.Minecraft.getInstance(), clientTarget));
        }
        String target = System.getProperty("galacticraft.compat.server-test");
        if (target == null) return;
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> Checks.start(target, event.getServer(), check(target)));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post event) -> Checks.tick(target, event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> Thread.ofPlatform().name("compat-test-exit")
                .start(() -> System.exit(Checks.passed() ? 0 : 1)));
    }

    public static void require(boolean valid, String message) {
        Checks.require(valid, message);
    }

    private static Consumer<MinecraftServer> check(String target) {
        return switch (target) {
            case "mekanism" -> MekanismCheck::check;
            case "coldsweat" -> ColdSweatCheck::check;
            case "thermoo" -> ThermooCheck::check;
            case "cctweaked" -> ComputerCraftCheck::check;
            case "create" -> CreateCheck::check;
            case "lootr" -> LootrCheck::check;
            case "ae2" -> AE2Check::check;
            case "refinedstorage" -> RefinedStorageCheck::check;
            case "farmersdelight" -> FarmersDelightCheck::check;
            case "sable" -> SableCheck::check;
            case "voicechat" -> VoicechatCheck::check;
            default -> s -> require(false, "No compat check named " + target);
        };
    }
}
