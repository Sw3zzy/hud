package ru.shizuu.rpmhud.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.shizuu.rpmhud.Hud;

/** Боссбары (в том числе погоду) рисует сам HUD. */
@Mixin(BossBarHud.class)
public class BossBarHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void rpmhud$render(DrawContext context, CallbackInfo ci) {
        if (Hud.read() != null) ci.cancel();
    }
}
