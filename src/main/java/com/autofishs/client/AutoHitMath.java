package com.autofishs.client;

/** Pure angle calculations used by the Starcatcher auto-hit decision. */
public final class AutoHitMath
{
    private AutoHitMath() {}

    /** Shortest unsigned angular distance between two degree values, in [0, 180]. */
    public static int angularDistance(float a, float b)
    {
        float diff = Math.abs(normalize(a) - normalize(b));
        if (diff > 180f) diff = 360f - diff;
        return Math.round(diff);
    }

    /**
     * PERFECT requires proximity to the center while remaining inside the strict window
     * accepted by Starcatcher. Integer half-width matches the host's hit check.
     */
    public static boolean isNearCenter(float pointerPos, float spotPos, int thickness, int configuredLeeway)
    {
        int halfWidth = thickness / 2;
        int effective = Math.max(0, Math.min(configuredLeeway, Math.max(0, halfWidth - 1)));
        return angularDistance(pointerPos, spotPos) <= effective;
    }

    private static float normalize(float degrees)
    {
        return (degrees % 360f + 360f) % 360f;
    }
}
