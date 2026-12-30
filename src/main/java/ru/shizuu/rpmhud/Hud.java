package ru.shizuu.rpmhud;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ClientBossBar;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.text.Text;
import ru.shizuu.rpmhud.mixin.BossBarAccessor;

public final class Hud {
    /** Значения со скорборда или null, если это не игровой сервер RPM. */
    public static Map<String, String> read() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return null;
        Scoreboard board = mc.world.getScoreboard();
        ScoreboardObjective side = board.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (side == null) return null;
        Map<String, String> data = new HashMap<>();
        data.put("title", strip(side.getDisplayName().getString()).replace(" | ", " "));
        for (ScoreboardEntry entry : board.getScoreboardEntries(side)) {
            Team team = board.getScoreHolderTeam(entry.owner());
            String raw = Team.decorateName(team, entry.name()).getString();
            String plain = strip(raw).trim();
            int colon = raw.indexOf(": ");
            if (plain.startsWith("\u25cf")) {
                data.put("time", plain.replace("\u25cf", "").trim());
            } else if (plain.contains(": ") && colon >= 0) {
                String key = plain.substring(0, plain.indexOf(": "));
                String value = raw.substring(colon + 2).trim();
                // Звёздам нужны цвета, остальным значениям нет
                data.put(key, key.equals("Розыск") ? value : strip(value).trim());
            }
        }
        return data.containsKey("Наличка") ? data : null;
    }

    private static String strip(String s) {
        return s.replaceAll("\u00a7.", "");
    }

    /** Блок HUD: стандартное место, размер и отрисовка от точки 0,0. */
    public record Block(String id, int x, int y, int w, int h, Runnable draw) {
        public float scale() { return Config.get().place(id).scale; }
        public int left() { return x + Config.get().place(id).dx; }
        public int top() { return y + Config.get().place(id).dy; }
        public boolean contains(double mx, double my) {
            return mx >= left() && mx <= left() + w * scale() && my >= top() && my <= top() + h * scale();
        }
    }

    public static void render(DrawContext ctx) {
        if (MinecraftClient.getInstance().currentScreen instanceof EditScreen) return;
        Map<String, String> data = read();
        if (data != null) draw(ctx, data, false);
    }

    /** Значения для предпросмотра, когда ты не на сервере. */
    public static Map<String, String> sample() {
        return Map.of("title", "RPM SOUTH", "time", "15:26 / 23.12.2026", "В штате", "142",
                "Розыск", "\u272a\u272a\u272a\u272a\u272a", "Уровень", "66 (38/67)",
                "Наличка", "231$", "Должность", "Секретарь", "Работа", "Правительство");
    }

    public static void draw(DrawContext ctx, Map<String, String> data, boolean preview) {
        for (Block b : blocks(ctx, data, preview)) {
            ctx.getMatrices().push();
            ctx.getMatrices().translate(b.left(), b.top(), 0);
            ctx.getMatrices().scale(b.scale(), b.scale(), 1);
            b.draw().run();
            ctx.getMatrices().pop();
        }
    }

    public static List<Block> blocks(DrawContext ctx, Map<String, String> d, boolean preview) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity p = mc.player;
        TextRenderer font = mc.textRenderer;
        Palette c = Palette.current();
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        List<Block> list = new ArrayList<>();

        list.add(chip(ctx, font, "server", 8, 8, "", Text.literal(d.get("title")), c.accent()));
        list.add(chip(ctx, font, "time", 8, 27, "", Text.literal(d.getOrDefault("time", "")), c.text()));

        int ping = 0;
        if (p != null && mc.getNetworkHandler() != null) {
            var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
            if (entry != null) ping = entry.getLatency();
        }
        list.add(chip(ctx, font, "fps", 8, 46, "FPS", Text.literal(String.valueOf(mc.getCurrentFps())), c.text()));
        list.add(chip(ctx, font, "ping", 66, 46, "Пинг", Text.literal(ping + " мс"), c.text()));

        String staff = d.getOrDefault("В штате", "-"), stars = d.getOrDefault("Розыск", "-"),
                level = d.getOrDefault("Уровень", "-");
        int a = chipWidth(font, "В штате", Text.literal(staff)), b = chipWidth(font, "Розыск", Text.literal(stars)),
                e = chipWidth(font, "Уровень", Text.literal(level));
        int x = (w - a - b - e - 8) / 2;
        list.add(chip(ctx, font, "staff", x, 8, "В штате", Text.literal(staff), c.text()));
        list.add(chip(ctx, font, "wanted", x + a + 4, 8, "Розыск", Text.literal(stars), c.text()));
        list.add(chip(ctx, font, "level", x + a + b + 8, 8, "Уровень", Text.literal(level), c.text()));

        // Боссбары: погода и всё остальное, что присылает сервер
        List<ClientBossBar> bars = new ArrayList<>();
        if (p != null) bars.addAll(((BossBarAccessor) mc.inGameHud.getBossBarHud()).rpmhud$bars().values());
        List<Text> names = new ArrayList<>();
        for (ClientBossBar bar : bars) {
            if (!bar.getName().getString().isBlank()) names.add(bar.getName());
        }
        if (names.isEmpty() && preview) names.add(Text.literal("Время года: Зима | Погода: снежная"));
        int y = 27;
        for (int i = 0; i < names.size(); i++) {
            Text name = names.get(i);
            list.add(chip(ctx, font, "boss" + i, (w - chipWidth(font, "", name)) / 2, y, "", name, c.text()));
            y += 19;
        }

        list.add(new Block("vitals", 8, h - 40, 150, 34, () -> {
            panel(ctx, 0, 0, 150, 34);
            float health = p == null ? 20 : p.getHealth(), max = p == null ? 20 : p.getMaxHealth();
            int food = p == null ? 20 : p.getHungerManager().getFoodLevel();
            float stamina = p == null ? 1 : p.experienceProgress;
            bar(ctx, font, 6, 4, "Здоровье", String.valueOf((int) Math.ceil(health)), health / max, Palette.color("health"));
            bar(ctx, font, 6, 14, "Голод", String.valueOf(food), food / 20f, Palette.color("food"));
            bar(ctx, font, 6, 24, "Стамина", Math.round(stamina * 100) + "%", stamina, Palette.color("stamina"));
        }));

        list.add(row(ctx, font, "cash", w, h - 58, "Наличка", d.get("Наличка"), c.accent()));
        list.add(row(ctx, font, "post", w, h - 40, "Должность", d.getOrDefault("Должность", "-"), c.text()));
        list.add(row(ctx, font, "job", w, h - 22, "Работа", d.getOrDefault("Работа", "-"), c.text()));

        list.add(new Block("hotbar", w / 2 - 98, h - 26, 196, 20, () -> {
            for (int i = 0; i < 9; i++) {
                ItemStack stack = p == null ? ItemStack.EMPTY : p.getInventory().main.get(i);
                slot(ctx, font, p, stack, i * 22, 0, p != null && i == p.getInventory().selectedSlot);
            }
            if (p != null && !p.getOffHandStack().isEmpty()) slot(ctx, font, p, p.getOffHandStack(), -26, 0, false);
            if (p != null && p.getAir() < p.getMaxAir()) {
                float air = Math.max(0, p.getAir()) / (float) p.getMaxAir();
                panel(ctx, 0, -14, 196, 11);
                ctx.fill(4, -10, 192, -7, c.track());
                ctx.fill(4, -10, 4 + (int) (188 * air), -7, 0xFF6FC3F0);
            }
        }));
        return list;
    }

    public static void panel(DrawContext ctx, int x, int y, int w, int h) {
        Palette c = Palette.current();
        ctx.fill(x + 2, y, x + w - 2, y + h, c.border());
        ctx.fill(x, y + 2, x + w, y + h - 2, c.border());
        ctx.fill(x + 1, y + 1, x + w - 1, y + h - 1, c.border());
        ctx.fill(x + 2, y + 1, x + w - 2, y + h - 1, c.panel());
        ctx.fill(x + 1, y + 2, x + w - 1, y + h - 2, c.panel());
    }

    private static int chipWidth(TextRenderer font, String key, Text value) {
        return 14 + (key.isEmpty() ? 0 : font.getWidth(key) + 5) + font.getWidth(value);
    }

    private static Block chip(DrawContext ctx, TextRenderer font, String id, int x, int y, String key, Text value, int color) {
        int w = chipWidth(font, key, value);
        return new Block(id, x, y, w, 16, () -> {
            panel(ctx, 0, 0, w, 16);
            int tx = 7;
            if (!key.isEmpty()) {
                ctx.drawText(font, key, tx, 4, Palette.current().muted(), false);
                tx += font.getWidth(key) + 5;
            }
            ctx.drawText(font, value, tx, 4, color, false);
        });
    }

    private static Block row(DrawContext ctx, TextRenderer font, String id, int screen, int y, String key, String value, int color) {
        int w = Math.max(130, font.getWidth(key) + font.getWidth(value) + 24);
        return new Block(id, screen - w - 8, y, w, 16, () -> {
            panel(ctx, 0, 0, w, 16);
            ctx.drawText(font, key, 7, 4, Palette.current().muted(), false);
            ctx.drawText(font, value, w - 7 - font.getWidth(value), 4, color, false);
        });
    }

    private static void bar(DrawContext ctx, TextRenderer font, int x, int y, String name, String value, float part, int color) {
        Palette c = Palette.current();
        ctx.drawText(font, name, x, y, c.muted(), false);
        ctx.fill(x + 52, y + 3, x + 112, y + 5, c.track());
        ctx.fill(x + 52, y + 3, x + 52 + Math.round(60 * Math.max(0, Math.min(1, part))), y + 5, color);
        ctx.drawText(font, value, x + 138 - font.getWidth(value), y, c.text(), false);
    }

    private static void slot(DrawContext ctx, TextRenderer font, ClientPlayerEntity p, ItemStack stack, int x, int y, boolean selected) {
        panel(ctx, x, y, 20, 20);
        if (selected) ctx.drawBorder(x, y, 20, 20, Palette.current().accent());
        if (stack.isEmpty()) return;
        ctx.drawItem(p, stack, x + 2, y + 2, x);
        ctx.drawItemInSlot(font, stack, x + 2, y + 2);
    }
}
