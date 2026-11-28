package net.fyredeft.legacyboost.mixin.lod;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.fyredeft.legacyboost.config.LegacyBoostConfig;
import net.fyredeft.legacyboost.optimization.LegacyBoostOptimizationRuntime;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityLodReplacementMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private void legacyboost$applyDistanceCaps(Entity entity, Frustum frustum,
                                                double cameraX, double cameraY, double cameraZ,
                                                CallbackInfoReturnable<Boolean> cir) {
        LegacyBoostConfig config = LegacyBoostConfig.get();
        if (!config.lod.enableEntityDistanceCaps || entity == null) return;

        double distanceSquared = LegacyBoostOptimizationRuntime.distanceSquared(
                entity.getX(), entity.getY(), entity.getZ(), cameraX, cameraY, cameraZ);
        double maxDistance = config.lod.tier2Max;

        if (entity instanceof ExperienceOrbEntity) maxDistance = config.lod.xpOrbMax;
        else if (entity instanceof ItemEntity) maxDistance = config.lod.droppedItemMax;
        else if (entity instanceof HostileEntity) maxDistance = config.lod.hostileMax;
        else if (entity instanceof PassiveEntity) maxDistance = config.lod.passiveMax;

        if (LegacyBoostOptimizationRuntime.enabled("entity_type_caps")
                && config.lod.enableHardDistanceCull
                && !LegacyBoostOptimizationRuntime.allowEntityDistance(distanceSquared, maxDistance)) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
