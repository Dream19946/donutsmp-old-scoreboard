package dev.oldboard.test;

import dev.oldboard.OldBoardClient;
import dev.oldboard.OldBoardConfigScreen;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screen.Screen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

public class OldBoardClientTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext sp = context.worldBuilder().create()) {
            sp.getClientWorld().waitForChunksRender();

            // Imitate DonutSMP's new board: player name title, icon glyph + value per line, blank numbers.
            String[][] lines = {
                    {"a", "\ue001 9.2M"},
                    {"b", "\ue002 599"},
                    {"c", "\ue003 710"},
                    {"d", "\ue004 625"},
                    {"e", "\ue005 52d 2h"},
            };
            sp.getServer().runCommand("scoreboard objectives add sb dummy \"Eddi1183\"");
            sp.getServer().runCommand("scoreboard objectives modify sb numberformat blank");
            sp.getServer().runCommand("scoreboard objectives setdisplay sidebar sb");
            for (int i = 0; i < lines.length; i++) {
                sp.getServer().runCommand("scoreboard players set " + lines[i][0] + " sb " + (lines.length - i));
                sp.getServer().runCommand("scoreboard players display name " + lines[i][0] + " sb \"" + lines[i][1] + "\"");
            }
            context.waitTicks(20);

            context.runOnClient(client -> OldBoardClient.config.enabled = false);
            context.waitTicks(2);
            context.takeScreenshot("1-new-board");

            context.runOnClient(client -> {
                OldBoardClient.config.enabled = true;
                OldBoardClient.config.onlyOnDonut = false;
            });
            context.waitTicks(2);
            context.takeScreenshot("2-old-board");

            // Region 3 (NA West) and region 47 (Asia) from the DonutSMP region map.
            sp.getServer().runCommand("tp @a -50000 200 -50000");
            context.waitTicks(10);
            context.takeScreenshot("2b-na-west");
            sp.getServer().runCommand("tp @a -150000 200 0");
            context.waitTicks(10);
            context.takeScreenshot("2c-asia");

            // One shot per region for the gallery.
            sp.getServer().runCommand("time set midnight");
            sp.getServer().runCommand("weather clear");
            String[][] regions = {
                    {"na-east", "50000 200 0"},
                    {"na-west", "-50000 200 -50000"},
                    {"eu-central", "0 200 50000"},
                    {"eu-west", "-100000 200 50000"},
                    {"asia", "-150000 200 0"},
                    {"oceania", "-150000 200 -50000"},
            };
            for (String[] region : regions) {
                sp.getServer().runCommand("tp @a " + region[1] + " 0 -10");
                context.waitTicks(10);
                context.takeScreenshot("region-" + region[0]);
            }

            context.runOnClient(client -> OldBoardClient.config.onlyOnDonut = true);
            context.setScreen(() -> new OldBoardConfigScreen(null));
            context.waitTicks(2);
            context.takeScreenshot("3-config");
            context.setScreen(() -> null);
        }

        // Mod Menu: our entry in the mod list, and the settings screen its config button opens.
        if (!FabricLoader.getInstance().isModLoaded("modmenu")) {
            throw new AssertionError("Mod Menu is not loaded in the test run");
        }
        context.setScreen(() -> {
            try {
                return (Screen) Class.forName("com.terraformersmc.modmenu.gui.ModsScreen")
                        .getConstructor(Screen.class).newInstance((Screen) null);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
        context.waitTicks(5);
        context.takeScreenshot("4-modmenu-list");

        context.setScreen(() -> {
            try {
                Object integration = FabricLoader.getInstance().getEntrypoints("modmenu", Object.class).stream()
                        .filter(e -> e.getClass().getName().equals("dev.oldboard.ModMenuIntegration"))
                        .findFirst().orElseThrow(() -> new AssertionError("Mod Menu entrypoint not registered"));
                Object factory = integration.getClass().getMethod("getModConfigScreenFactory").invoke(integration);
                return (Screen) Class.forName("com.terraformersmc.modmenu.api.ConfigScreenFactory")
                        .getMethod("create", Screen.class).invoke(factory, (Screen) null);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        });
        context.waitTicks(2);
        context.takeScreenshot("5-modmenu-config");
        context.setScreen(() -> null);
    }
}
