package net.fyredeft.legacyboost.optimization;

import net.fyredeft.legacyboost.config.LegacyBoostConfig;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Allocation-conscious helpers shared by LegacyBoost feature mixins.
 * Every policy is opt-in through the matching config key. This class deliberately
 * contains no OpenGL calls: GL state is owned by Minecraft/OptiFine and must not
 * be shadow-cached without intercepting every external state mutation.
 */
public final class LegacyBoostOptimizationRuntime {
    private static final int TRIG_SIZE = 4096;
    private static final float[] SIN = new float[TRIG_SIZE];
    private static final float[] COS = new float[TRIG_SIZE];
    private static final int[] DIR_X = {0, 0, 0, 0, -1, 1};
    private static final int[] DIR_Y = {-1, 1, 0, 0, 0, 0};
    private static final int[] DIR_Z = {0, 0, -1, 1, 0, 0};
    private static final int[] REDSTONE = new int[16];
    private static final int[] XORS = new int[16];
    private static int xorCursor;
    private static int frame;
    private static long lastTranslucentSortFrame = -1L;
    private static long lastLightUpdateFrame = -1L;
    private static long lastWeatherFrame = -1L;
    private static final BoundedStringCache STRING_CACHE = new BoundedStringCache(512);

    static {
        for (int i = 0; i < TRIG_SIZE; i++) {
            double angle = i * (Math.PI * 2.0D / TRIG_SIZE);
            SIN[i] = (float) Math.sin(angle);
            COS[i] = (float) Math.cos(angle);
        }
        for (int i = 0; i < 16; i++) {
            int v = i * 17;
            REDSTONE[i] = (v << 16) | (v << 8) | 0xFF;
            XORS[i] = 0x9E3779B9 ^ (i * 0x45D9F3B);
        }
    }

    private LegacyBoostOptimizationRuntime() {}

    public static boolean enabled(String key) { return LegacyBoostConfig.enabled(key); }

    public static void beginFrame() { frame++; }
    public static int frame() { return frame; }

    public static float fastSin(float radians) {
        return SIN[((int) (radians * (TRIG_SIZE / (Math.PI * 2.0D)))) & (TRIG_SIZE - 1)];
    }
    public static float fastCos(float radians) {
        return COS[((int) (radians * (TRIG_SIZE / (Math.PI * 2.0D)))) & (TRIG_SIZE - 1)];
    }
    public static float fastSqrt(float value) {
        return value <= 0.0F ? 0.0F : (float) Math.sqrt(value);
    }
    public static double distanceSquared(double ax, double ay, double az,
                                         double bx, double by, double bz) {
        double x = ax - bx, y = ay - by, z = az - bz;
        return x * x + y * y + z * z;
    }

    /** Stable tier classification used by entity, armor and held-item render hooks. */
    public static int lodTier(double distanceSquared, double tier0, double tier1, double tier2) {
        if (distanceSquared <= tier0 * tier0) return 0;
        if (distanceSquared <= tier1 * tier1) return 1;
        if (distanceSquared <= tier2 * tier2) return 2;
        return 3;
    }

    public static boolean allowEntityDistance(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowParticle(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowBlockEntity(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowNametag(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowMapDetail(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowSignText(double distanceSquared, double maxDistance) {
        return distanceSquared <= maxDistance * maxDistance;
    }
    public static boolean allowArmorDetail(int tier) { return tier <= 1; }
    public static boolean allowHeldItemDetail(int tier) { return tier <= 1; }
    public static boolean allowEntityShadow(int tier) { return tier <= 1; }
    public static boolean allowBannerDetail(int tier) { return tier <= 1; }
    public static boolean allowPortalDetail(int tier) { return tier <= 1; }
    public static boolean allowBreakOverlay(int tier) { return tier <= 1; }

    /** A cheap frame gate; callers must still preserve gameplay/tick behavior. */
    public static boolean everyNthFrame(int interval) {
        return interval <= 1 || Math.floorMod(frame, interval) == 0;
    }
    public static boolean allowTranslucentSort() {
        if (lastTranslucentSortFrame == frame) return false;
        lastTranslucentSortFrame = frame;
        return true;
    }
    public static boolean allowLightUpdate() {
        if (lastLightUpdateFrame == frame) return false;
        lastLightUpdateFrame = frame;
        return true;
    }
    public static boolean allowWeatherUpdate() {
        if (lastWeatherFrame == frame) return false;
        lastWeatherFrame = frame;
        return true;
    }

    /** Reusable per-frame upload budget; never performs uploads on a worker thread. */
    public static final class UploadBudget {
        private int frameId = Integer.MIN_VALUE;
        private int used;
        public boolean acquire(int currentFrame, int maximumPerFrame) {
            if (frameId != currentFrame) { frameId = currentFrame; used = 0; }
            if (maximumPerFrame < 1 || used >= maximumPerFrame) return false;
            used++;
            return true;
        }
        public int used() { return used; }
    }

    /** Fixed-capacity FIFO string cache; bounded to prevent world/session growth. */
    public static final class BoundedStringCache {
        private final int capacity;
        private final LinkedHashMap<String, String> values;
        public BoundedStringCache(final int capacity) {
            this.capacity = Math.max(16, capacity);
            this.values = new LinkedHashMap<String, String>(this.capacity, 0.75F, true) {
                @Override protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                    return size() > BoundedStringCache.this.capacity;
                }
            };
        }
        public synchronized String getOrCompute(String key, String value) {
            String old = values.get(key);
            if (old != null) return old;
            values.put(key, value);
            return value;
        }
        public synchronized void clear() { values.clear(); }
        public synchronized int size() { return values.size(); }
    }

    /** Reusable direction offsets avoid allocating BlockPos/Direction vectors in loops. */
    public static int directionX(int ordinal) { return DIR_X[ordinal % 6]; }
    public static int directionY(int ordinal) { return DIR_Y[ordinal % 6]; }
    public static int directionZ(int ordinal) { return DIR_Z[ordinal % 6]; }

    public static int redstoneColor(int power) { return REDSTONE[Math.max(0, Math.min(15, power))]; }

    /** Xorshift32 for cosmetic-only randomness; never use for gameplay or security. */
    public static int nextVisualRandom() {
        int x = XORS[xorCursor++ & 15];
        x ^= x << 13; x ^= x >>> 17; x ^= x << 5;
        XORS[(xorCursor - 1) & 15] = x;
        return x;
    }

    public static String cacheDebugString(String key, String computed) {
        return STRING_CACHE.getOrCompute(key, computed);
    }
    public static void clearSessionCaches() { STRING_CACHE.clear(); }

    /** Safe empty-stack fast path predicate, independent of item implementation details. */
    public static boolean isEmptyStackCount(int count) { return count <= 0; }
    public static boolean isEmptySection(int nonAirBlockCount) { return nonAirBlockCount <= 0; }
    public static boolean skipAirRayStep(boolean isAir) { return isAir; }
    public static boolean inAudioRange(double distanceSquared, double maxRange) {
        return distanceSquared <= maxRange * maxRange;
    }
    public static boolean shouldThrottleUnfocused(boolean focused, int frameCounter, int interval) {
        return !focused && interval > 1 && Math.floorMod(frameCounter, interval) != 0;
    }
}
