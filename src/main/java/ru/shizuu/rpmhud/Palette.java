package ru.shizuu.rpmhud;

public record Palette(String name, int panel, int border, int accent, int muted, int text, int track) {
    public static final Palette[] ALL = {
        new Palette("Midnight", 0xEB0B0F22, 0xFF2C3668, 0xFF93A5FF, 0xFF98A1C8, 0xFFEEF1F6, 0xFF171E3D),
        new Palette("Графит", 0xEB17181C, 0xFF3A3D45, 0xFFE4E6EB, 0xFF9A9EA8, 0xFFF4F5F7, 0xFF2A2C33),
        new Palette("Мята", 0xEB0F1F1D, 0xFF2A524B, 0xFF8FD9C0, 0xFF93B5AD, 0xFFEFF7F4, 0xFF1A332F),
        new Palette("Роза", 0xEB221019, 0xFF5C2C45, 0xFFF29BBB, 0xFFC09AAB, 0xFFF9EEF2, 0xFF371B29),
        new Palette("Светлая", 0xF0F1F2F7, 0xFFC5C9DA, 0xFF4757C9, 0xFF5E647E, 0xFF161A2E, 0xFFD8DBE8)
    };

    /** Ключи и названия цветов, которые можно менять по отдельности. */
    public static final String[][] KEYS = {
        {"panel", "Фон панелей"}, {"border", "Рамки"}, {"accent", "Акцент"}, {"text", "Основной текст"},
        {"muted", "Подписи"}, {"track", "Слоты и полоски"}, {"health", "Здоровье"},
        {"food", "Голод"}, {"stamina", "Стамина"}
    };

    public static int color(String key) {
        Integer own = Config.get().colors.get(key);
        if (own != null) return own;
        Palette p = ALL[Math.floorMod(Config.get().palette, ALL.length)];
        return switch (key) {
            case "panel" -> p.panel;
            case "border" -> p.border;
            case "text" -> p.text;
            case "muted" -> p.muted;
            case "track" -> p.track;
            case "health" -> 0xFFE8849B;
            case "food" -> 0xFFE6B980;
            default -> p.accent;
        };
    }

    public static Palette current() {
        return new Palette("", color("panel"), color("border"), color("accent"), color("muted"), color("text"), color("track"));
    }
}
