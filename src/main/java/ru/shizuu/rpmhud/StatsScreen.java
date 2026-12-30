package ru.shizuu.rpmhud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class StatsScreen extends Screen {
    private final Screen parent;

    public StatsScreen(Screen parent) {
        super(Text.literal("RPM HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 196, y = height / 2 + 92;
        button("Блоки HUD", x, y, () -> client.setScreen(new EditScreen(this)));
        button("Инвентарь", x + 79, y, () -> client.setScreen(new InventoryEditScreen(this)));
        button("Цвета", x + 158, y, () -> client.setScreen(new ColorScreen(this)));
        addDrawableChild(ButtonWidget.builder(dimName(), b -> {
            Config.get().noDim = !Config.get().noDim;
            Config.get().save();
            b.setMessage(dimName());
        }).dimensions(x + 237, y, 76, 20).build());
        button("Закрыть", x + 316, y, this::close);
    }

    private static Text dimName() {
        return Text.literal(Config.get().noDim ? "Фон: чистый" : "Фон: тёмный");
    }

    private void button(String name, int x, int y, Runnable action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(name), b -> action.run()).dimensions(x, y, 76, 20).build());
    }

    private void tile(DrawContext ctx, int x, int y, String name, String value) {
        Hud.panel(ctx, x, y, 96, 32);
        ctx.drawText(textRenderer, name, x + 6, y + 6, Palette.color("muted"), false);
        ctx.drawText(textRenderer, value, x + 6, y + 18, Palette.color("text"), false);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x90000000);
        int x = width / 2 - 204, y = height / 2 - 118;
        Stats s = Stats.get();
        Hud.panel(ctx, x, y, 408, 236);
        ctx.drawText(textRenderer, "RP Статистика", x + 10, y + 9, Palette.color("accent"), false);
        if (client.player != null) {
            String name = client.player.getName().getString();
            PlayerSkinDrawer.draw(ctx, client.player.getSkinTextures(), x + 382, y + 5, 16);
            ctx.drawText(textRenderer, name, x + 376 - textRenderer.getWidth(name), y + 9, Palette.color("text"), false);
        }
        tile(ctx, x + 8, y + 26, "Сегодня", Stats.time(s.lastDays(1)));
        tile(ctx, x + 107, y + 26, "За 7 дней", Stats.time(s.lastDays(7)));
        tile(ctx, x + 206, y + 26, "За 30 дней", Stats.time(s.lastDays(30)));
        tile(ctx, x + 305, y + 26, "За всё время", Stats.time(s.total()));
        tile(ctx, x + 8, y + 61, "В среднем/день", Stats.time(s.averagePerDay()));
        tile(ctx, x + 107, y + 61, "Получено $", String.valueOf(s.earned));
        tile(ctx, x + 206, y + 61, "Потрачено $", String.valueOf(s.spent));
        tile(ctx, x + 305, y + 61, "Дней в игре", String.valueOf(s.days.size()));

        double hours = s.total() / 3600000.0;
        int current = 0;
        for (int i = 0; i < Stats.HOURS.length; i++) if (hours >= Stats.HOURS[i]) current = i;
        Hud.panel(ctx, x + 8, y + 97, 195, 108);
        ctx.drawText(textRenderer, "Твой титул", x + 16, y + 106, Palette.color("muted"), false);
        ctx.drawText(textRenderer, Stats.TITLES[current], x + 16, y + 122, Palette.color("accent"), false);
        float part = 1;
        String next = "Все титулы получены";
        if (current + 1 < Stats.HOURS.length) {
            part = (float) ((hours - Stats.HOURS[current]) / (Stats.HOURS[current + 1] - Stats.HOURS[current]));
            next = "До «" + Stats.TITLES[current + 1] + "»: " + (int) Math.ceil(Stats.HOURS[current + 1] - hours) + " ч";
        }
        ctx.fill(x + 16, y + 142, x + 194, y + 147, Palette.color("track"));
        ctx.fill(x + 16, y + 142, x + 16 + (int) (178 * part), y + 147, Palette.color("accent"));
        ctx.drawText(textRenderer, next, x + 16, y + 155, Palette.color("text"), false);
        ctx.drawText(textRenderer, "Считается с установки мода", x + 16, y + 188, Palette.color("muted"), false);

        Hud.panel(ctx, x + 206, y + 97, 195, 108);
        for (int i = 0; i < Stats.TITLES.length; i++) {
            int color = i <= current ? Palette.color("text") : Palette.color("muted");
            String hoursText = Stats.HOURS[i] + " ч";
            ctx.drawText(textRenderer, (i <= current ? "★ " : "☆ ") + Stats.TITLES[i], x + 214, y + 103 + i * 12, color, false);
            ctx.drawText(textRenderer, hoursText, x + 393 - textRenderer.getWidth(hoursText), y + 103 + i * 12, color, false);
        }
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }
}
