package com.autofishs.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecastTrackerTest
{
    private final RecastTracker tracker = new RecastTracker();

    private void assertIdle()
    {
        for (int i = 0; i < 60; i++) assertFalse(tracker.tick(false, false, true));
    }

    private void assertNextCatchRecastsOnce()
    {
        assertFalse(tracker.tick(true, false, true));
        for (int i = 0; i < 20; i++) assertFalse(tracker.tick(false, false, true));
        assertTrue(tracker.tick(false, false, true));
        assertIdle();
    }

    @Test
    void firstCastIsManualAndSubsequentCatchesCanRepeat()
    {
        assertIdle();
        assertNextCatchRecastsOnce();
        assertNextCatchRecastsOnce();
    }

    @Test
    void switchingAwayOrDisablingCancelsPendingClick()
    {
        assertIdle();
        tracker.tick(true, false, true);
        tracker.tick(false, false, true);
        tracker.reset();
        assertIdle();
        assertNextCatchRecastsOnce();
    }

    @Test
    void resumingWithAnOldBobberDoesNotStartAnotherChain()
    {
        assertIdle();
        tracker.tick(true, false, true);
        tracker.reset();
        assertFalse(tracker.tick(true, false, true));
        assertIdle();
        assertNextCatchRecastsOnce();
    }

    @Test
    void openingAMinigameWithoutCastingCannotStartFishing()
    {
        assertIdle();
        for (int i = 0; i < 30; i++) assertFalse(tracker.tick(false, true, true));
        assertIdle();
    }

    @Test
    void realCastWaitsForMinigameAfterBobberDisappears()
    {
        assertIdle();
        assertFalse(tracker.tick(true, false, true));
        for (int i = 0; i < 60; i++) assertFalse(tracker.tick(false, true, true));
        for (int i = 0; i < 20; i++) assertFalse(tracker.tick(false, false, true));
        assertTrue(tracker.tick(false, false, true));
        assertIdle();
    }

    @Test
    void newCastSupersedesOldDelayAndWaitsForReelCooldown()
    {
        assertIdle();
        tracker.tick(true, false, true);
        for (int i = 0; i < 18; i++) assertFalse(tracker.tick(false, false, true));
        assertFalse(tracker.tick(true, false, true));
        for (int i = 0; i < 30; i++) assertFalse(tracker.tick(false, false, false));
        for (int i = 0; i < 20; i++) assertFalse(tracker.tick(false, false, true));
        assertTrue(tracker.tick(false, false, true));
    }
}
