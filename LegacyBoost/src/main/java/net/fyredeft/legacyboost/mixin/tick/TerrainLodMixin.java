package net.fyredeft.legacyboost.mixin.tick;

import net.minecraft.client.render.WorldRenderer;
import net.fyredeft.legacyboost.util.FrameTracker;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Establishes a render-frame boundary for later frame-budgeted terrain features. */
@Mixin(WorldRenderer.class)
public abstract class TerrainLodMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void legacyboost$beginFrame(CallbackInfo ci) {
        FrameTracker.beginFrame();
    }
}
