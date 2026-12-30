package ru.shizuu.rpmhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ColorScreen extends Screen {
    private final Screen parent;
    private int selected = 0;

    public ColorScreen(Screen parent) {
        super(Text.literal("Цвета"));
        this.parent = parent;
    }

    private String key() {
        return Palette.KEYS[selected][0];
    }

    @Override
    protected void init() {
        int x = width / 2 - 160, y = height / 2 - 110;
        for (int i = 0; i < Palette.KEYS.length; i++) {
            int index = i;
            addDrawableChild(ButtonWidget.builder(Text.literal((i == selected ? "> " : "") + Palette.KEYS[i][1]), b -> {
                selected = index;
                clearAndInit();
            }).dimensions(x, y + i * 21, 130, 20).build());
        }
        String[] names = {"Красный", "Зелёный", "Синий", "Непрозрачность"};
        int[] shifts = {16, 8, 0, 24};
        for (int i = 0; i < 4; i++) addDrawableChild(new Channel(x + 150, y + 40 + i * 24, names[i], shifts[i]));

        TextFieldWidget hex = new TextFieldWidget(textRenderer, x + 150, y + 140, 170, 20, Text.literal("HEX"));
        hex.setMaxLength(7);
        hex.setText(String.format("#%06X", Palette.color(key()) & 0xFFFFFF));
        hex.setChangedListener(value -> {
            if (value.matches("#[0-9a-fA-F]{6}")) {
                int alpha = Palette.color(key()) & 0xFF000000;
                Config.get().colors.put(key(), alpha | Integer.parseInt(value.substring(1), 16));
            }
        });
        addDrawableChild(hex);

        addDrawableChild(ButtonWidget.builder(Text.literal("Палитра: "
                + Palette.ALL[Math.floorMod(Config.get().palette, Palette.ALL.length)].name()), b -> {
            Config.get().palette = Math.floorMod(Config.get().palette + 1, Palette.ALL.length);
            Config.get().colors.clear();
            clearAndInit();
        }).dimensions(x + 150, y + 164, 170, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить этот цвет"), b -> {
            Config.get().colors.remove(key());
            clearAndInit();
        }).dimensions(x, y + 196, 130, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close()).dimensions(x + 150, y + 196, 170, 20).build());
    }

    private class Channel extends SliderWidget {
        private final String name;
        private final int shift;

        Channel(int x, int y, String name, int shift) {
            super(x, y, 170, 20, Text.empty(), ((Palette.color(key()) >>> shift) & 255) / 255.0);
            this.name = name;
            this.shift = shift;
            updateMessage();
        }

        @Override
        protected void updateMessage() {
            setMessage(Text.literal(name + ": " + (int) Math.round(value * 255)));
        }

        @Override
        protected void applyValue() {
            int color = Palette.color(key()) & ~(255 << shift);
            Config.get().colors.put(key(), color | ((int) Math.round(value * 255) << shift));
        }
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
        int x = width / 2 - 160, y = height / 2 - 110;
        Hud.panel(ctx, x + 150, y, 170, 32);
        ctx.drawText(textRenderer, Palette.KEYS[selected][1], x + 158, y + 6, Palette.color("text"), false);
        ctx.drawText(textRenderer, "Пример подписи", x + 158, y + 18, Palette.color("muted"), false);
        ctx.fill(x + 280, y + 6, x + 312, y + 26, Palette.color(key()));
    }

    @Override
    public void close() {
        Config.get().save();
        client.setScreen(parent);
    }
}
