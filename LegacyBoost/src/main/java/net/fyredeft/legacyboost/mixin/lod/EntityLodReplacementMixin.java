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
        double dx = entity.getX() - cameraX;
        double dy = entity.getY() - cameraY;
        double dz = entity.getZ() - cameraZ;
        double distanceSquared = dx * dx + dy * dy + dz * dz;
        double maxDistance = config.lod.tier2Max;
        if (entity instanceof ExperienceOrbEntity) maxDistance = config.lod.xpOrbMax;
        else if (entity instanceof ItemEntity) maxDistance = config.lod.droppedItemMax;
        else if (entity instanceof HostileEntity) maxDistance = config.lod.hostileMax;
        else if (entity instanceof PassiveEntity) maxDistance = config.lod.passiveMax;
        if (config.lod.enableHardDistanceCull && distanceSquared > maxDistance * maxDistance) {
            cir.setReturnValue(Boolean.FALSE);
        }
    }
}
