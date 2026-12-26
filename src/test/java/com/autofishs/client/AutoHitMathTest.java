package com.autofishs.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AutoHitMathTest
{
    @Test
    void angularDistanceUsesShortestPathAcrossZero()
    {
        assertEquals(2, AutoHitMath.angularDistance(359, 1));
        assertEquals(2, AutoHitMath.angularDistance(-1, 1));
    }

    @Test
    void angularDistanceIsSymmetricAndBounded()
    {
        assertEquals(180, AutoHitMath.angularDistance(0, 180));
        assertEquals(180, AutoHitMath.angularDistance(180, 0));
        assertEquals(10, AutoHitMath.angularDistance(350, 0));
    }

    @Test
    void perfectModeHonoursConfiguredLeeway()
    {
        assertTrue(AutoHitMath.isNearCenter(104, 100, 30, 6));
        assertFalse(AutoHitMath.isNearCenter(107, 100, 30, 6));
    }

    @Test
    void perfectModeClampsLeewayInsideStrictSpotWindow()
    {
        // Thickness 15 produces a strict host window |delta| < 7.
        assertTrue(AutoHitMath.isNearCenter(106, 100, 15, 45));
        assertFalse(AutoHitMath.isNearCenter(107, 100, 15, 45));
    }

    @Test
    void perfectModeHandlesThinAndInvalidLeewaySafely()
    {
        assertTrue(AutoHitMath.isNearCenter(100, 100, 1, 6));
        assertFalse(AutoHitMath.isNearCenter(101, 100, 1, 6));
        assertTrue(AutoHitMath.isNearCenter(100, 100, 30, -1));
        assertFalse(AutoHitMath.isNearCenter(101, 100, 30, -1));
    }

    @Test
    void perfectUsesEffectiveWidthAcrossTheSeam()
    {
        // A modifier can shrink or expand the window without moving the spot.
        assertFalse(AutoHitMath.isNearCenter(357, 1, 8, 10));
        assertTrue(AutoHitMath.isNearCenter(357, 1, 10, 10));
        assertFalse(AutoHitMath.isNearCenter(357, 1, 10, 3));
    }
}
