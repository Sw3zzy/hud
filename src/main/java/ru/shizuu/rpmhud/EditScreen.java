package ru.shizuu.rpmhud;

import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class EditScreen extends Screen {
    private final Screen parent;
    private Hud.Block dragged;
    private double grabX, grabY;
    private DrawContext last;

    public EditScreen(Screen parent) {
        super(Text.literal("RPM HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 75, y = height / 2 - 20;
        addDrawableChild(ButtonWidget.builder(Text.literal("Вернуть блоки на место"), button ->
                Config.get().blocks.keySet().removeIf(id -> !id.startsWith("inv.")))
                .dimensions(x, y, 150, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), button -> close())
                .dimensions(x, y + 24, 150, 20).build());
    }

    private Map<String, String> data() {
        Map<String, String> real = Hud.read();
        return real != null ? real : Hud.sample();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, width, height, 0x70000000);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        last = context;
        Hud.draw(context, data(), true);
        for (Hud.Block b : Hud.blocks(context, data(), true)) {
            if (b.contains(mouseX, mouseY)) {
                context.drawBorder(b.left() - 1, b.top() - 1, (int) (b.w() * b.scale()) + 2,
                        (int) (b.h() * b.scale()) + 2, 0xFFFFFFFF);
            }
        }
        context.drawCenteredTextWithShadow(textRenderer,
                "Тяни блок мышкой, колёсиком меняй размер, правая кнопка сбрасывает блок",
                width / 2, height / 2 - 34, 0xFFFFFFFF);
    }

    private Hud.Block at(double x, double y) {
        if (last == null) return null;
        for (Hud.Block b : Hud.blocks(last, data(), true)) {
            if (b.contains(x, y)) return b;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        Hud.Block b = at(x, y);
        if (b == null) return false;
        if (button == 1) {
            Config.get().blocks.remove(b.id());
        } else {
            dragged = b;
            grabX = x - b.left();
            grabY = y - b.top();
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragged == null) return super.mouseDragged(x, y, button, dx, dy);
        Config.Place place = Config.get().place(dragged.id());
        place.dx = (int) (x - grabX) - dragged.x();
        place.dy = (int) (y - grabY) - dragged.y();
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragged = null;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        Hud.Block b = at(x, y);
        if (b == null) return false;
        Config.Place place = Config.get().place(b.id());
        place.scale = Math.max(0.5f, Math.min(2.5f, place.scale + (float) vertical * 0.1f));
        return true;
    }

    @Override
    public void close() {
        Config.get().save();
        client.setScreen(parent);
    }
}
