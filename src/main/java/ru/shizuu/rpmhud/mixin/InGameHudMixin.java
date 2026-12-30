package ru.shizuu.rpmhud.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.scoreboard.ScoreboardObjective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.shizuu.rpmhud.Hud;

/** Прячет обычные элементы только тогда, когда на скорборде есть данные RPM. */
@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderScoreboardSidebar", at = @At("HEAD"), cancellable = true)
    private void rpmhud$sidebar(DrawContext context, ScoreboardObjective objective, CallbackInfo ci) {
        if (Hud.read() != null) ci.cancel();
    }

    @Inject(method = "renderStatusBars", at = @At("HEAD"), cancellable = true)
    private void rpmhud$bars(DrawContext context, CallbackInfo ci) {
        if (Hud.read() != null) ci.cancel();
    }

    @Inject(method = "renderExperienceBar", at = @At("HEAD"), cancellable = true)
    private void rpmhud$xp(DrawContext context, int x, CallbackInfo ci) {
        if (Hud.read() != null) ci.cancel();
    }

    @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
    private void rpmhud$hotbar(float tickDelta, DrawContext context, CallbackInfo ci) {
        if (Hud.read() != null) {
            Hud.render(context);
            ci.cancel();
        }
    }
}
