package dev.nova.mixin;

import dev.nova.module.ModuleManager;
import dev.nova.module.impl.Zoom;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void novaclient$zoom(Camera camera, float tickDelta, boolean changingFov,
                                 CallbackInfoReturnable<Double> cir) {
        Zoom zoom = ModuleManager.get(Zoom.class);
        if (zoom == null) return;
        double d = zoom.divisor();
        if (d != 1.0) {
            cir.setReturnValue(cir.getReturnValue() / d);
        }
    }
}
