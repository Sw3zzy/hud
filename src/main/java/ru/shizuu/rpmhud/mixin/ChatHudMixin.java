package ru.shizuu.rpmhud.mixin;

import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.screen.ChatScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.shizuu.rpmhud.Hud;
import ru.shizuu.rpmhud.Palette;

/** Только панель под чатом: сам текст, клики и прокрутка остаются обычными. */
@Mixin(ChatHud.class)
public abstract class ChatHudMixin {
    @Shadow @Final private List<ChatHudLine.Visible> visibleMessages;

    @Shadow public abstract int getWidth();
    @Shadow public abstract double getChatScale();
    @Shadow public abstract int getVisibleLineCount();

    @Inject(method = "render", at = @At("HEAD"))
    private void rpmhud$panel(DrawContext ctx, int currentTick, int mouseX, int mouseY, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (Hud.read() == null) return;
        boolean open = mc.currentScreen instanceof ChatScreen;
        int lines = 0;
        for (int i = 0; i < visibleMessages.size() && lines < getVisibleLineCount(); i++) {
            if (!open && currentTick - visibleMessages.get(i).addedTime() >= 200) break;
            lines++;
        }
        if (lines == 0) return;

        double scale = getChatScale();
        int lineHeight = (int) (9.0 * (mc.options.getChatLineSpacing().getValue() + 1.0));
        int bottom = (int) Math.floor((ctx.getScaledWindowHeight() - 40) / scale);
        int top = (int) ((bottom - lines * lineHeight) * scale) - 14;
        int width = (int) ((Math.ceil(getWidth() / scale) + 12) * scale);
        Hud.panel(ctx, 1, top, width, (int) (bottom * scale) - top + 2);
        ctx.drawText(mc.textRenderer, "Чат", 7, top + 4, Palette.current().accent(), false);
    }
}
