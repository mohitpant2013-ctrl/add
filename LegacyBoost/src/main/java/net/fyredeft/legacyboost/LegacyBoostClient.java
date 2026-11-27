package net.fyredeft.legacyboost;

import net.fabricmc.api.ClientModInitializer;
import net.fyredeft.legacyboost.config.LegacyBoostConfig;
import net.fyredeft.legacyboost.util.FrameTracker;

public final class LegacyBoostClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LegacyBoostConfig.load();
        FrameTracker.reset();
        System.out.println("[LegacyBoost] Batch 1 initialized (Minecraft 1.16.5 / Java 8).");
    }
}
