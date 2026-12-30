package ru.shizuu.rpmhud.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.shizuu.rpmhud.Config;

/** Убирает затемнение фона в инвентаре, если это включено. */
@Mixin(Screen.class)
public class ScreenMixin {
    @Inject(method = "renderInGameBackground", at = @At("HEAD"), cancellable = true)
    private void rpmhud$noDim(DrawContext context, CallbackInfo ci) {
        if (Config.get().noDim && (Object) this instanceof InventoryScreen) ci.cancel();
    }
}
