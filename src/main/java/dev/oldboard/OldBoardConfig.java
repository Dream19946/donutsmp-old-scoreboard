package dev.oldboard;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class OldBoardConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path PATH = FabricLoader.getInstance().getConfigDir().resolve("donutoldboard.json");

    public boolean enabled = true;
    public boolean onlyOnDonut = true;
    public boolean showMoney = true;
    public boolean showShards = true;
    public boolean showKills = true;
    public boolean showDeaths = true;
    public boolean showKeyall = true;
    public boolean showPlaytime = true;
    public boolean showTeam = true;
    public boolean showFooter = true;
    public boolean textShadow = false;
    public boolean regionFooter = true;
    public String titleText = "Donut SMP";
    public String teamText = "OldScoreBoard";
    public String footerText = "DonutSMP";

    public static OldBoardConfig load() {
        if (Files.exists(PATH)) {
            try (Reader reader = Files.newBufferedReader(PATH)) {
                OldBoardConfig config = GSON.fromJson(reader, OldBoardConfig.class);
                if (config != null) {
                    return config;
                }
            } catch (Exception e) {
                OldBoardClient.LOGGER.warn("Could not read {}, using defaults", PATH, e);
            }
        }
        OldBoardConfig config = new OldBoardConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException e) {
            OldBoardClient.LOGGER.warn("Could not save {}", PATH, e);
        }
    }
}
