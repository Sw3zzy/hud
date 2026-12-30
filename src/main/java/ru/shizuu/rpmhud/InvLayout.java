package ru.shizuu.rpmhud;

import java.util.Map;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;

/** Блоки инвентаря: положение, размер (шаг слотов) и отрисовка панелей. */
public final class InvLayout {
    public static final String[] IDS = {"inv.person", "inv.bag", "inv.quick", "inv.info"};

    public record Box(int x, int y, int w, int h, int step) {
        public boolean contains(double mx, double my) {
            return mx >= x && my >= y && mx < x + w && my < y + h;
        }
    }

    public static Box box(String id, int width, int height) {
        Config.Place p = Config.get().place(id);
        int s = Math.max(18, Math.min(26, p.spacing));
        int left = (width - 276) / 2, top = (height - 200) / 2;
        return switch (id) {
            case "inv.person" -> new Box(left + p.dx, top + p.dy, 96, 122 + (s - 18) * 4, s);
            case "inv.bag" -> new Box(left + 102 + p.dx, top + p.dy, s * 9 + 12, s * 3 + 26, s);
            case "inv.quick" -> new Box(left + 102 + p.dx, top + 86 + p.dy, s * 9 + 12, s + 22, s);
            default -> new Box(left + p.dx, top + 128 + p.dy, 150, 70, s);
        };
    }

    public static void draw(DrawContext ctx, TextRenderer font, int width, int height, Map<String, String> data) {
        String[] titles = {"ПЕРСОНАЖ", "РЮКЗАК", "БЫСТРЫЙ ДОСТУП", "ИНФО"};
        for (int i = 0; i < IDS.length; i++) {
            Box b = box(IDS[i], width, height);
            Hud.panel(ctx, b.x(), b.y(), b.w(), b.h());
            ctx.drawText(font, titles[i], b.x() + 6, b.y() + 6, Palette.color("muted"), false);
        }
        Box info = box("inv.info", width, height);
        int line = info.y() + 20;
        for (String key : new String[] {"Должность", "Работа", "Образование", "Наличка"}) {
            String value = font.trimToWidth(data.getOrDefault(key, "-"), 70);
            ctx.drawText(font, key, info.x() + 6, line, Palette.color("muted"), false);
            ctx.drawText(font, value, info.x() + info.w() - 6 - font.getWidth(value), line, Palette.color("text"), false);
            line += 12;
        }
    }

    public static void slot(DrawContext ctx, int x, int y) {
        ctx.fill(x - 1, y - 1, x + 17, y + 17, Palette.color("border"));
        ctx.fill(x, y, x + 16, y + 16, Palette.color("track"));
    }

    /** Места слотов по номерам PlayerScreenHandler: 5-8 броня, 9-35 рюкзак, 36-44 хотбар, 45 вторая рука. */
    public static int[] slotPos(int i, int width, int height) {
        if (i >= 5 && i <= 8) {
            Box b = box("inv.person", width, height);
            return new int[] {b.x() + 8, b.y() + 20 + (i - 5) * b.step()};
        }
        if (i >= 9 && i <= 35) {
            Box b = box("inv.bag", width, height);
            return new int[] {b.x() + 7 + (i - 9) % 9 * b.step(), b.y() + 20 + (i - 9) / 9 * b.step()};
        }
        if (i >= 36 && i <= 44) {
            Box b = box("inv.quick", width, height);
            return new int[] {b.x() + 7 + (i - 36) * b.step(), b.y() + 18};
        }
        if (i == 45) {
            Box b = box("inv.person", width, height);
            return new int[] {b.x() + 8, b.y() + 24 + 4 * b.step()};
        }
        return new int[] {-9999, -9999};
    }
}
