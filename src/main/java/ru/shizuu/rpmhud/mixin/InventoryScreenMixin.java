package ru.shizuu.rpmhud.mixin;

import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ingame.AbstractInventoryScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.gui.screen.recipebook.RecipeBookWidget;
import net.minecraft.client.gui.widget.TexturedButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.shizuu.rpmhud.Hud;
import ru.shizuu.rpmhud.InvLayout;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractInventoryScreen<PlayerScreenHandler> {
    @Shadow @Final private RecipeBookWidget recipeBook;

    @Unique private static int[][] rpmhud$original;
    @Unique private Map<String, String> rpmhud$data;

    private InventoryScreenMixin(PlayerScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void rpmhud$init(CallbackInfo ci) {
        if (client.interactionManager.hasCreativeInventory()) return;
        List<Slot> slots = handler.slots;
        if (rpmhud$original == null) {
            rpmhud$original = new int[slots.size()][];
            for (int i = 0; i < slots.size(); i++) rpmhud$original[i] = new int[] {slots.get(i).x, slots.get(i).y};
        }
        rpmhud$data = Hud.read();
        if (rpmhud$data != null) {
            if (recipeBook.isOpen()) recipeBook.toggleOpen();
            for (Element child : List.copyOf(children())) {
                if (child instanceof TexturedButtonWidget) remove(child);
            }
            // Слоты задаются в координатах экрана
            x = 0;
            y = 0;
            backgroundWidth = width;
            backgroundHeight = height;
        }
        for (int i = 0; i < slots.size(); i++) {
            int[] pos = rpmhud$data == null ? rpmhud$original[i] : InvLayout.slotPos(i, width, height);
            SlotAccessor slot = (SlotAccessor) slots.get(i);
            slot.rpmhud$setX(pos[0]);
            slot.rpmhud$setY(pos[1]);
        }
    }

    @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
    private void rpmhud$background(DrawContext ctx, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        if (rpmhud$data == null) return;
        ci.cancel();
        InvLayout.draw(ctx, textRenderer, width, height, rpmhud$data);
        for (Slot slot : handler.slots) {
            if (slot.x >= 0) InvLayout.slot(ctx, slot.x, slot.y);
        }
        InvLayout.Box b = InvLayout.box("inv.person", width, height);
        InventoryScreen.drawEntity(ctx, b.x() + 30, b.y() + 20, b.x() + 90, b.y() + b.h() - 6, 38, 0.0625f,
                mouseX, mouseY, client.player);
    }

    @Inject(method = "drawForeground", at = @At("HEAD"), cancellable = true)
    private void rpmhud$foreground(DrawContext ctx, int mouseX, int mouseY, CallbackInfo ci) {
        if (rpmhud$data != null) ci.cancel();
    }

    /** Иначе щелчок по передвинутому блоку выбрасывал бы предмет. */
    @Inject(method = "isClickOutsideBounds", at = @At("HEAD"), cancellable = true)
    private void rpmhud$outside(double mouseX, double mouseY, int left, int top, int button,
                                CallbackInfoReturnable<Boolean> cir) {
        if (rpmhud$data == null) return;
        boolean inside = false;
        for (String id : InvLayout.IDS) inside |= InvLayout.box(id, width, height).contains(mouseX, mouseY);
        cir.setReturnValue(!inside);
    }
}
