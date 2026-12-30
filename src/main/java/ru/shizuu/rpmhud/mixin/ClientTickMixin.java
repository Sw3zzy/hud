package ru.shizuu.rpmhud.mixin;

import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.shizuu.rpmhud.Hud;
import ru.shizuu.rpmhud.Stats;

@Mixin(MinecraftClient.class)
public class ClientTickMixin {
    @Unique private int rpmhud$ticks;

    @Inject(method = "tick", at = @At("TAIL"))
    private void rpmhud$tick(CallbackInfo ci) {
        if (++rpmhud$ticks >= 20) {
            rpmhud$ticks = 0;
            Stats.tick(Hud.read());
        }
    }

    @Inject(method = "stop", at = @At("HEAD"))
    private void rpmhud$stop(CallbackInfo ci) {
        Stats.save();
    }
}
