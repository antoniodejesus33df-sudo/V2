package com.hudforge.mixin;

import com.hudforge.Cfg;
import com.hudforge.InventoryStyles;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.function.Function;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {

    @Redirect(method = "drawBackground",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/DrawContext;drawTexture(Ljava/util/function/Function;Lnet/minecraft/util/Identifier;IIFFIIII)V"),
            require = 0)
    private void hudforge$background(DrawContext ctx, Function<Identifier, RenderLayer> layers, Identifier tex,
                                     int x, int y, float u, float v, int w, int h, int tw, int th) {
        if (Cfg.get().inventory.enabled) {
            InventoryStyles.draw(ctx, x, y, w, h, ((InventoryScreen) (Object) this).getScreenHandler().slots);
        } else {
            ctx.drawTexture(layers, tex, x, y, u, v, w, h, tw, th);
        }
    }
}
