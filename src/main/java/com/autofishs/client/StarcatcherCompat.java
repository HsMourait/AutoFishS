package com.autofishs.client;

import com.autofishs.AutoFishS;
import com.wdiscute.starcatcher.bobentity.FishingBobEntity;
import com.wdiscute.starcatcher.minigame.ActiveSweetSpot;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import net.minecraft.network.syncher.EntityDataAccessor;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Resolve only the changing Starcatcher members, once per client. */
final class StarcatcherCompat
{
    private StarcatcherCompat() {}

    private static final Field TOURNAMENT = resolveTournament();
    private static final Method PRECISE = resolvePointer();

    private static Field resolveTournament()
    {
        for (String name : new String[]{"TournamentLayer", "TournamentOverlay"})
        {
            try
            {
                return Class.forName("com.wdiscute.starcatcher.tournament." + name, false,
                        StarcatcherCompat.class.getClassLoader()).getField("tournament");
            }
            catch (ClassNotFoundException | NoSuchFieldException ignored) { /* Renamed during SC3. */ }
        }
        AutoFishS.LOGGER.warn("Cannot check Starcatcher tournament state, suspending automation");
        return null;
    }

    static boolean inTournament()
    {
        if (TOURNAMENT == null) return true;
        try { return TOURNAMENT.get(null) != null; }
        catch (IllegalAccessException inaccessible) { return true; }
    }

    private static Method resolvePointer()
    {
        try { return FishingMinigameScreen.class.getMethod("getHandlePosPrecise"); }
        catch (NoSuchMethodException legacy) { return null; }
    }

    static float pointerPosition(FishingMinigameScreen screen)
    {
        if (PRECISE != null)
        {
            try { return (float) PRECISE.invoke(screen); }
            catch (ReflectiveOperationException ignored) { /* Use the last tick's position. */ }
        }
        return screen.handlePos;
    }

    private static final EntityDataAccessor<?> BITE = resolveBite();
    private static final Method HITBOX = resolveHitbox();
    private static boolean hitboxFailed;

    private static EntityDataAccessor<?> resolveBite()
    {
        for (String name : new String[]{"BITING", "STATE"})
        {
            try
            {
                Object field = FishingBobEntity.class.getField(name).get(null);
                if (field instanceof EntityDataAccessor<?> accessor) return accessor;
            }
            catch (NoSuchFieldException ignored) { /* Try the pre-5.0 field. */ }
            catch (IllegalAccessException e)
            {
                AutoFishS.LOGGER.warn("Cannot access Starcatcher bite state", e);
                return null;
            }
        }
        AutoFishS.LOGGER.warn("Unknown Starcatcher bite state, disabling Starcatcher auto-reel");
        return null;
    }

    static boolean isBiting(FishingBobEntity bobber)
    {
        if (BITE == null) return false;
        Object value = bobber.getEntityData().get(BITE);
        return Boolean.TRUE.equals(value) || Integer.valueOf(3).equals(value);
    }

    private static Method resolveHitbox()
    {
        try
        {
            return FishingMinigameScreen.class.getMethod("getHitbox", ActiveSweetSpot.class);
        }
        catch (NoSuchMethodException ignored)
        {
            return null; // Before 6.0 the displayed thickness was the scoring width.
        }
    }

    static int hitbox(FishingMinigameScreen screen, ActiveSweetSpot spot)
    {
        if (HITBOX == null) return spot.thickness;
        if (hitboxFailed) return 0;
        try
        {
            return (int) HITBOX.invoke(screen, spot);
        }
        catch (ReflectiveOperationException | ClassCastException e)
        {
            hitboxFailed = true;
            AutoFishS.LOGGER.warn("Cannot determine Starcatcher hitbox, disabling auto-hit", e);
            return 0;
        }
    }

    static boolean canHit(FishingMinigameScreen screen, ActiveSweetSpot spot)
    {
        if (!spot.canHit) return false;
        for (var modifier : screen.getModifiers())
            if (!modifier.canHitSpot(screen, spot)) return false;
        return true;
    }
}
