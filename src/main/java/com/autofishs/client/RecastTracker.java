package com.autofishs.client;

/** Only a new fishing session observed after an idle tick can start a recast chain. */
final class RecastTracker
{
    private enum Phase { WAIT_FOR_IDLE, IDLE, FISHING, WAIT_TO_CAST }

    private Phase phase = Phase.WAIT_FOR_IDLE;
    private int delay;

    void reset()
    {
        phase = Phase.WAIT_FOR_IDLE;
        delay = 0;
    }

    boolean tick(boolean hasBobber, boolean inMinigame, boolean cooldownOver)
    {
        // A minigame can outlive a cast, but opening a screen alone is not a cast.
        if (!hasBobber && inMinigame) return false;

        if (phase == Phase.WAIT_FOR_IDLE)
        {
            if (!hasBobber) phase = Phase.IDLE;
            return false;
        }
        if (hasBobber)
        {
            phase = Phase.FISHING;
            return false;
        }
        if (phase == Phase.FISHING)
        {
            phase = Phase.WAIT_TO_CAST;
            delay = 20;
        }
        if (phase != Phase.WAIT_TO_CAST || !cooldownOver) return false;
        if (delay > 0)
        {
            delay--;
            return false;
        }

        // A failed click must not retry until a new session is observed.
        phase = Phase.IDLE;
        return true;
    }
}
