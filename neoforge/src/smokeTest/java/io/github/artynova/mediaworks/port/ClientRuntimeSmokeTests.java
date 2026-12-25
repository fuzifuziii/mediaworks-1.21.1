package io.github.artynova.mediaworks.port;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.ScreenEvent;

/** Opt-in launch check: waits for an actually rendered title screen, then exits. */
public final class ClientRuntimeSmokeTests {
    private static int renderedFrames;

    public static void register() {
        NeoForge.EVENT_BUS.addListener(ClientRuntimeSmokeTests::render);
        if (Boolean.getBoolean("mediaworks.portGameSmokeTest")) ClientGameSmokeTests.register();
    }

    private static void render(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof TitleScreen) || ++renderedFrames < 5) return;
        LogUtils.getLogger().info("MEDIAWORKS_CLIENT_SMOKE_TESTS_PASSED");
        if (Boolean.getBoolean("mediaworks.portGameSmokeTest")) {
            if (renderedFrames == 5) Minecraft.getInstance().execute(ClientGameSmokeTests::openWorld);
        } else Minecraft.getInstance().stop();
    }

    private ClientRuntimeSmokeTests() {}
}
