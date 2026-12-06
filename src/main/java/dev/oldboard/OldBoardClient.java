package dev.oldboard;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;

public class OldBoardClient implements ClientModInitializer {
    public static final String MOD_ID = "donutoldboard";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static OldBoardConfig config;

    private static KeyBinding toggleKey;
    private static KeyBinding configKey;

    @Override
    public void onInitializeClient() {
        config = OldBoardConfig.load();

        KeyBinding.Category category = KeyBinding.Category.create(Identifier.of(MOD_ID, "main"));
        toggleKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.donutoldboard.toggle", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
        configKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.donutoldboard.config", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_P, category));

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> dispatcher.register(
                ClientCommandManager.literal("oldboard")
                        .executes(ctx -> {
                            // The chat screen closes after the command runs, so open ours on the next frame.
                            MinecraftClient client = ctx.getSource().getClient();
                            client.send(() -> client.setScreen(new OldBoardConfigScreen(null)));
                            return 1;
                        })
                        .then(ClientCommandManager.literal("team")
                                .then(ClientCommandManager.argument("name", StringArgumentType.greedyString())
                                        .executes(ctx -> {
                                            config.teamText = StringArgumentType.getString(ctx, "name");
                                            config.save();
                                            ctx.getSource().sendFeedback(Text.translatable("donutoldboard.team.set", config.teamText)
                                                    .formatted(Formatting.GREEN));
                                            return 1;
                                        })))));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PingTracker.tick(client);
            while (toggleKey.wasPressed()) {
                config.enabled = !config.enabled;
                config.save();
                if (client.player != null) {
                    client.player.sendMessage(config.enabled
                            ? Text.translatable("donutoldboard.toggled.on").formatted(Formatting.GREEN)
                            : Text.translatable("donutoldboard.toggled.off").formatted(Formatting.RED), true);
                }
            }
            while (configKey.wasPressed()) {
                client.setScreen(new OldBoardConfigScreen(null));
            }
        });
    }

    /** Whether the old board should replace the server's sidebar right now. */
    public static boolean isActive(MinecraftClient client) {
        if (!config.enabled) {
            return false;
        }
        if (!config.onlyOnDonut) {
            return true;
        }
        ServerInfo server = client.getCurrentServerEntry();
        return server != null && server.address != null
                && server.address.toLowerCase(Locale.ROOT).contains("donutsmp");
    }
}
