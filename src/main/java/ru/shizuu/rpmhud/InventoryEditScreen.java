package ru.shizuu.rpmhud;

import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public class InventoryEditScreen extends Screen {
    private final Screen parent;
    private String dragged;
    private double lastX, lastY;

    public InventoryEditScreen(Screen parent) {
        super(Text.literal("Инвентарь"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addDrawableChild(ButtonWidget.builder(Text.literal("Сбросить"), b ->
                Config.get().blocks.keySet().removeIf(id -> id.startsWith("inv.")))
                .dimensions(width / 2 - 104, height - 24, 100, 20).build());
        addDrawableChild(ButtonWidget.builder(Text.literal("Готово"), b -> close())
                .dimensions(width / 2 + 4, height - 24, 100, 20).build());
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x80000000);
        Map<String, String> data = Hud.read();
        InvLayout.draw(ctx, textRenderer, width, height, data != null ? data : Hud.sample());
        for (int i = 5; i <= 45; i++) {
            int[] p = InvLayout.slotPos(i, width, height);
            InvLayout.slot(ctx, p[0], p[1]);
        }
        ctx.drawCenteredTextWithShadow(textRenderer, "Тяни блок мышкой, колёсиком меняй размер", width / 2, 6, 0xFFFFFFFF);
    }

    private String at(double x, double y) {
        for (int i = InvLayout.IDS.length - 1; i >= 0; i--) {
            if (InvLayout.box(InvLayout.IDS[i], width, height).contains(x, y)) return InvLayout.IDS[i];
        }
        return null;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (super.mouseClicked(x, y, button)) return true;
        dragged = at(x, y);
        lastX = x;
        lastY = y;
        return dragged != null;
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (dragged == null) return false;
        Config.Place place = Config.get().place(dragged);
        int moveX = (int) (x - lastX), moveY = (int) (y - lastY);
        place.dx += moveX;
        place.dy += moveY;
        lastX += moveX;
        lastY += moveY;
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragged = null;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        String id = at(x, y);
        if (id == null) return false;
        Config.Place place = Config.get().place(id);
        place.spacing = Math.max(18, Math.min(26, place.spacing + (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public void close() {
        Config.get().save();
        client.setScreen(parent);
    }
}
