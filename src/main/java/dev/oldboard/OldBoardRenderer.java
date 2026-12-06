package dev.oldboard;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.number.NumberFormat;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.MutableText;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.world.World;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reads the values out of DonutSMP's new sidebar (icon + value per line) and draws the old layout instead.
 */
public final class OldBoardRenderer {
    private static final Comparator<ScoreboardEntry> ENTRY_ORDER = Comparator.comparing(ScoreboardEntry::value)
            .reversed()
            .thenComparing(ScoreboardEntry::owner, String.CASE_INSENSITIVE_ORDER);

    private static final Pattern LABELED = Pattern.compile(
            "^(money|balance|shards|kills|deaths|playtime|keyall|team)\\s*:?\\s*(.*)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern NUMBER = Pattern.compile("^\\$?\\s*[0-9][0-9.,]*\\s*[KMBTkmbt]?$");
    private static final Pattern DURATION = Pattern.compile("^(\\d+\\s*[ydhms]\\s*)+$");

    private static final int WHITE = 0xFFFFFFFF;
    private static final int LABEL_COLOR = 0xFFFFFF;
    private static final int TITLE_START = 0x007CF9;
    private static final int TITLE_END = 0x00C6F9;
    private static final int MONEY_COLOR = 0x00FF00;
    private static final int SHARDS_COLOR = 0xA504FC;
    private static final int KILLS_COLOR = 0xFF0000;
    private static final int DEATHS_COLOR = 0xFC7703;
    private static final int KEYALL_COLOR = 0x00A2FF;
    private static final int PLAYTIME_COLOR = 0xFFE700;
    private static final int TEAM_COLOR = 0x00A2FF;
    private static final int FOOTER_COLOR = 0xA0A0A0;
    private static final int PING_COLOR = 0x00A2FF;

    // Icon characters; DonutSMP's resource pack draws these as its own icons.
    private static final String MONEY_ICON = "$";
    private static final String SHARDS_ICON = "\u2605";
    private static final String KILLS_ICON = "\uD83D\uDDE1";
    private static final String DEATHS_ICON = "\u2620";
    private static final String KEYALL_ICON = "\u231B";
    private static final String PLAYTIME_ICON = "\u231A";
    private static final String TEAM_ICON = "\uD83E\uDE93";

    private static final int LINE_HEIGHT = 9;

    // Last values read from the server board, kept so a half-updated board never flickers to "?".
    private static String money = "?";
    private static String shards = "?";
    private static String kills = "?";
    private static String deaths = "?";
    private static String playtime = "?";

    private OldBoardRenderer() {
    }

    public static void render(MinecraftClient client, DrawContext context, ScoreboardObjective objective) {
        readServerBoard(objective);

        OldBoardConfig config = OldBoardClient.config;
        TextRenderer font = client.textRenderer;
        boolean shadow = config.textShadow;

        List<Text> rows = new ArrayList<>();
        rows.add(Text.empty());
        if (config.showMoney) rows.add(stat(MONEY_ICON, true, "Money", money, MONEY_COLOR));
        if (config.showShards) rows.add(stat(SHARDS_ICON, false, "Shards:", shards, SHARDS_COLOR));
        if (config.showKills) rows.add(stat(KILLS_ICON, false, "Kills:", kills, KILLS_COLOR));
        if (config.showDeaths) rows.add(stat(DEATHS_ICON, false, "Deaths:", deaths, DEATHS_COLOR));
        if (config.showKeyall) rows.add(stat(KEYALL_ICON, false, "Keyall:", keyallCountdown(), KEYALL_COLOR));
        if (config.showPlaytime) rows.add(stat(PLAYTIME_ICON, false, "Playtime:", playtime, PLAYTIME_COLOR));
        if (config.showTeam) rows.add(stat(TEAM_ICON, false, "Team:", config.teamText, TEAM_COLOR));
        if (config.showFooter) {
            rows.add(Text.empty());
            rows.add(footer(client, footerName(client, config)));
        }

        Text title = gradient(config.titleText, TITLE_START, TITLE_END).styled(s -> s.withBold(true));
        int titleWidth = font.getWidth(title);
        int width = titleWidth;
        for (Text row : rows) {
            width = Math.max(width, font.getWidth(row));
        }

        // Same placement as the vanilla sidebar: right edge, vertically around the middle.
        int count = rows.size();
        int bottom = context.getScaledWindowHeight() / 2 + count * LINE_HEIGHT / 3;
        int left = context.getScaledWindowWidth() - width - 3;
        int right = context.getScaledWindowWidth() - 3 + 2;
        int top = bottom - count * LINE_HEIGHT;
        int bodyBg = client.options.getTextBackgroundColor(0.3F);
        int titleBg = client.options.getTextBackgroundColor(0.4F);

        context.fill(left - 2, top - LINE_HEIGHT - 1, right, top - 1, titleBg);
        context.fill(left - 2, top - 1, right, bottom, bodyBg);
        context.drawText(font, title, left + width / 2 - titleWidth / 2, top - LINE_HEIGHT, WHITE, shadow);

        for (int i = 0; i < count; i++) {
            context.drawText(font, rows.get(i), left, top + i * LINE_HEIGHT, WHITE, shadow);
        }
    }

    private static Text stat(String icon, boolean boldIcon, String label, String value, int color) {
        // Siblings of an empty root, so the icon's bold style doesn't leak into the label.
        return Text.empty()
                .append(Text.literal(icon).withColor(color).styled(s -> s.withBold(boldIcon)))
                .append(Text.literal(" " + label + " ").withColor(LABEL_COLOR))
                .append(Text.literal(value).withColor(color));
    }

    private static MutableText gradient(String text, int start, int end) {
        MutableText out = Text.empty();
        int last = Math.max(1, text.length() - 1);
        for (int i = 0; i < text.length(); i++) {
            float t = (float) i / last;
            int r = Math.round(((start >> 16) & 0xFF) + (((end >> 16) & 0xFF) - ((start >> 16) & 0xFF)) * t);
            int g = Math.round(((start >> 8) & 0xFF) + (((end >> 8) & 0xFF) - ((start >> 8) & 0xFF)) * t);
            int b = Math.round((start & 0xFF) + ((end & 0xFF) - (start & 0xFF)) * t);
            out.append(Text.literal(String.valueOf(text.charAt(i))).withColor((r << 16) | (g << 8) | b));
        }
        return out;
    }

    /** The region you are standing in (overworld only), falling back to the custom footer text. */
    private static String footerName(MinecraftClient client, OldBoardConfig config) {
        if (config.regionFooter && client.player != null && client.world != null
                && client.world.getRegistryKey() == World.OVERWORLD) {
            String region = Regions.at(client.player.getX(), client.player.getZ());
            if (region != null) {
                return region;
            }
        }
        return config.footerText;
    }

    private static Text footer(MinecraftClient client, String name) {
        MutableText text = Text.literal(name).withColor(FOOTER_COLOR);
        int ping = PingTracker.getPing(client);
        if (ping >= 0) {
            text.append(Text.literal(" (").withColor(FOOTER_COLOR))
                    .append(Text.literal(ping + "ms").withColor(PING_COLOR))
                    .append(Text.literal(")").withColor(FOOTER_COLOR));
        }
        return text;
    }

    /** Keyall used to happen every full hour, so show the time left until the next one. */
    private static String keyallCountdown() {
        LocalTime now = LocalTime.now();
        int left = 3600 - (now.getMinute() * 60 + now.getSecond());
        return (left / 60) + "m " + (left % 60) + "s";
    }

    private static void readServerBoard(ScoreboardObjective objective) {
        Scoreboard scoreboard = objective.getScoreboard();
        NumberFormat numberFormat = objective.getNumberFormatOr(StyledNumberFormat.RED);

        List<String> lines = scoreboard.getScoreboardEntries(objective).stream()
                .filter(entry -> !entry.hidden())
                .sorted(ENTRY_ORDER)
                .limit(15L)
                .map(entry -> {
                    Team team = scoreboard.getScoreHolderTeam(entry.owner());
                    String name = plain(Team.decorateName(team, entry.name()));
                    String score = plain(entry.formatted(numberFormat));
                    return (name + " " + score).replaceAll("\\s+", " ").trim();
                })
                .toList();

        String[] numbers = new String[4];
        int numberIndex = 0;
        String time = null;

        for (String line : lines) {
            if (line.isEmpty()) {
                continue;
            }
            Matcher labeled = LABELED.matcher(line);
            if (labeled.matches()) {
                String value = labeled.group(2).trim();
                switch (labeled.group(1).toLowerCase(Locale.ROOT)) {
                    case "money", "balance" -> numbers[0] = value;
                    case "shards" -> numbers[1] = value;
                    case "kills" -> numbers[2] = value;
                    case "deaths" -> numbers[3] = value;
                    case "playtime" -> time = value;
                    default -> {
                    }
                }
                continue;
            }
            if (time == null && DURATION.matcher(line).matches()) {
                time = line;
            } else if (NUMBER.matcher(line).matches()) {
                while (numberIndex < numbers.length && numbers[numberIndex] != null) {
                    numberIndex++;
                }
                if (numberIndex < numbers.length) {
                    numbers[numberIndex++] = line.replace("$", "").trim();
                }
            }
        }

        if (numbers[0] != null) money = numbers[0];
        if (numbers[1] != null) shards = numbers[1];
        if (numbers[2] != null) kills = numbers[2];
        if (numbers[3] != null) deaths = numbers[3];
        if (time != null) playtime = time;
    }

    /**
     * Plain ASCII text of a component. Resource-pack icons (private-use glyphs, or symbols drawn with a
     * custom font) are dropped; letters and digits are kept even if the server renders them in a custom font.
     */
    private static String plain(Text text) {
        StringBuilder out = new StringBuilder();
        text.visit((StringVisitable.StyledVisitor<Void>) (style, string) -> {
            boolean defaultFont = StyleSpriteSource.DEFAULT.equals(style.getFont());
            for (int i = 0; i < string.length(); i++) {
                char c = string.charAt(i);
                if (c == '§') {
                    i++; // legacy formatting code, skip it and its code character
                } else if (c < 0x20 || c > 0x7E) {
                    out.append(' ');
                } else if (defaultFont || Character.isLetterOrDigit(c) || c == '.' || c == ',' || c == ' ' || c == ':') {
                    out.append(c);
                } else {
                    out.append(' ');
                }
            }
            return Optional.empty();
        }, net.minecraft.text.Style.EMPTY);
        return out.toString();
    }
}
