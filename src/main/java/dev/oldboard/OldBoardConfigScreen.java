package dev.oldboard;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Supplier;

public class OldBoardConfigScreen extends Screen {
    private static final int BUTTON_WIDTH = 150;
    private static final int FIELD_WIDTH = 120;

    private final @Nullable Screen parent;
    private TextFieldWidget titleField;
    private TextFieldWidget teamField;
    private TextFieldWidget footerField;
    private int fieldLabelY;

    public OldBoardConfigScreen(@Nullable Screen parent) {
        super(Text.translatable("donutoldboard.config.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        OldBoardConfig c = OldBoardClient.config;
        int leftX = width / 2 - BUTTON_WIDTH - 5;
        int rightX = width / 2 + 5;
        int y = 32;

        toggle(leftX, y, "enabled", () -> c.enabled, v -> c.enabled = v);
        toggle(rightX, y, "onlyOnDonut", () -> c.onlyOnDonut, v -> c.onlyOnDonut = v);
        y += 22;
        toggle(leftX, y, "showMoney", () -> c.showMoney, v -> c.showMoney = v);
        toggle(rightX, y, "showShards", () -> c.showShards, v -> c.showShards = v);
        y += 22;
        toggle(leftX, y, "showKills", () -> c.showKills, v -> c.showKills = v);
        toggle(rightX, y, "showDeaths", () -> c.showDeaths, v -> c.showDeaths = v);
        y += 22;
        toggle(leftX, y, "showKeyall", () -> c.showKeyall, v -> c.showKeyall = v);
        toggle(rightX, y, "showPlaytime", () -> c.showPlaytime, v -> c.showPlaytime = v);
        y += 22;
        toggle(leftX, y, "showTeam", () -> c.showTeam, v -> c.showTeam = v);
        toggle(rightX, y, "showFooter", () -> c.showFooter, v -> c.showFooter = v);
        y += 22;
        toggle(leftX, y, "textShadow", () -> c.textShadow, v -> c.textShadow = v);
        toggle(rightX, y, "regionFooter", () -> c.regionFooter, v -> c.regionFooter = v);
        y += 28;

        fieldLabelY = y;
        y += 11;
        int fieldsLeft = width / 2 - (FIELD_WIDTH * 3 + 10) / 2;
        titleField = field(fieldsLeft, y, "titleText", c.titleText);
        teamField = field(fieldsLeft + FIELD_WIDTH + 5, y, "teamText", c.teamText);
        footerField = field(fieldsLeft + (FIELD_WIDTH + 5) * 2, y, "footerText", c.footerText);
        y += 28;

        addDrawableChild(ButtonWidget.builder(ScreenTexts.DONE, button -> close())
                .dimensions(width / 2 - 100, Math.min(y, height - 26), 200, 20)
                .build());
    }

    private void toggle(int x, int y, String key, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        addDrawableChild(ButtonWidget.builder(toggleLabel(key, getter.get()), button -> {
            setter.accept(!getter.get());
            button.setMessage(toggleLabel(key, getter.get()));
        }).dimensions(x, y, BUTTON_WIDTH, 20).build());
    }

    private static Text toggleLabel(String key, boolean value) {
        return Text.translatable("donutoldboard.config." + key).append(": ")
                .append(value ? ScreenTexts.ON.copy().formatted(Formatting.GREEN) : ScreenTexts.OFF.copy().formatted(Formatting.RED));
    }

    private TextFieldWidget field(int x, int y, String key, String value) {
        TextFieldWidget field = new TextFieldWidget(textRenderer, x, y, FIELD_WIDTH, 20, Text.translatable("donutoldboard.config." + key));
        field.setMaxLength(48);
        field.setText(value);
        return addDrawableChild(field);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float deltaTicks) {
        super.render(context, mouseX, mouseY, deltaTicks);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFFFF);
        drawFieldLabel(context, titleField, "titleText");
        drawFieldLabel(context, teamField, "teamText");
        drawFieldLabel(context, footerField, "footerText");
    }

    private void drawFieldLabel(DrawContext context, TextFieldWidget field, String key) {
        context.drawTextWithShadow(textRenderer, Text.translatable("donutoldboard.config." + key),
                field.getX(), fieldLabelY, 0xFFA0A0A0);
    }

    @Override
    public void close() {
        OldBoardConfig c = OldBoardClient.config;
        c.titleText = titleField.getText();
        c.teamText = teamField.getText();
        c.footerText = footerField.getText();
        c.save();
        client.setScreen(parent);
    }
}
