package net.fyredeft.legacyboost.util;

/** Lightweight per-frame counter. Accessed only from the client render thread. */
public final class FrameTracker {
    private static long frame;
    private FrameTracker() { }
    public static void reset() { frame = 0L; }
    public static void beginFrame() { frame++; }
    public static long getFrame() { return frame; }
}
