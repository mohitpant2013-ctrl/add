package net.fyredeft.legacyboost.mixin.math;

import net.fyredeft.legacyboost.config.LegacyBoostConfig;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(MathHelper.class)
public abstract class FastMathAndMemoryMixin {
    private static final int LEGACYBOOST_TABLE_SIZE = 4096;
    private static final float[] LEGACYBOOST_SINE = new float[LEGACYBOOST_TABLE_SIZE];
    static {
        for (int i = 0; i < LEGACYBOOST_TABLE_SIZE; i++) {
            LEGACYBOOST_SINE[i] = (float) Math.sin((double) i * Math.PI * 2.0D / LEGACYBOOST_TABLE_SIZE);
        }
    }

    /** @author LegacyBoost @reason Smaller lookup table for legacy CPUs. */
    @Overwrite
    public static float sin(float value) {
        if (!LegacyBoostConfig.get().core.fastTrig4096) return (float) Math.sin(value);
        return LEGACYBOOST_SINE[(int) (value * 651.8986469F) & (LEGACYBOOST_TABLE_SIZE - 1)];
    }

    /** @author LegacyBoost @reason Cosine shares the 4096-entry sine table. */
    @Overwrite
    public static float cos(float value) {
        if (!LegacyBoostConfig.get().core.fastTrig4096) return (float) Math.cos(value);
        return LEGACYBOOST_SINE[((int) (value * 651.8986469F) + 1024) & (LEGACYBOOST_TABLE_SIZE - 1)];
    }
}
