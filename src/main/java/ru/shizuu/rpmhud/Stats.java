package ru.shizuu.rpmhud;

import com.google.gson.Gson;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.loader.api.FabricLoader;

/** Онлайн на серверах RPM по дням и изменения налички. */
public class Stats {
    public Map<String, Long> days = new TreeMap<>();
    public long earned, spent;

    private static Stats instance;
    private static long last, saved, cash = -1;

    public static final String[] TITLES = {"Новичок", "Прохожий", "Местный", "Горожанин", "Старожил", "Ветеран", "Легенда", "Живой миф"};
    public static final int[] HOURS = {0, 5, 25, 75, 200, 500, 1000, 2000};

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("rpmhud-stats.json");
    }

    public static Stats get() {
        if (instance == null) {
            try {
                if (Files.exists(file())) instance = new Gson().fromJson(Files.readString(file()), Stats.class);
            } catch (Exception e) {
                // Повреждённый файл сохраняем в сторону, чтобы не затереть статистику
                try {
                    Files.move(file(), file().resolveSibling("rpmhud-stats.broken.json"));
                } catch (Exception ignored) {
                }
            }
            if (instance == null) instance = new Stats();
        }
        return instance;
    }

    /** Вызывается раз в секунду. */
    public static void tick(Map<String, String> data) {
        long now = System.currentTimeMillis();
        if (data == null) {
            if (last != 0) save();
            last = 0;
            cash = -1;
            return;
        }
        Stats s = get();
        if (last != 0) s.days.merge(LocalDate.now().toString(), Math.min(now - last, 5000), Long::sum);
        last = now;
        String digits = data.getOrDefault("Наличка", "").replaceAll("[^0-9]", "");
        if (!digits.isEmpty() && digits.length() < 16) {
            long value = Long.parseLong(digits);
            if (cash >= 0 && value > cash) s.earned += value - cash;
            if (cash >= 0 && value < cash) s.spent += cash - value;
            cash = value;
        }
        if (now - saved > 30000) save();
    }

    public static void save() {
        saved = System.currentTimeMillis();
        try {
            Files.writeString(file(), new Gson().toJson(get()));
        } catch (Exception e) {
            System.err.println("RPM HUD: статистика не сохранена: " + e);
        }
    }

    /** Миллисекунды за последние n дней, включая сегодня. */
    public long lastDays(int n) {
        String from = LocalDate.now().minusDays(n - 1L).toString();
        return days.entrySet().stream().filter(e -> e.getKey().compareTo(from) >= 0).mapToLong(Map.Entry::getValue).sum();
    }

    public long total() {
        return days.values().stream().mapToLong(Long::longValue).sum();
    }

    public long averagePerDay() {
        if (days.isEmpty()) return 0;
        LocalDate first = LocalDate.parse(days.keySet().stream().min(String::compareTo).get());
        return total() / Math.max(1, ChronoUnit.DAYS.between(first, LocalDate.now()) + 1);
    }

    public static String time(long ms) {
        long minutes = ms / 60000;
        return minutes / 60 + " ч " + minutes % 60 + " м";
    }
}
