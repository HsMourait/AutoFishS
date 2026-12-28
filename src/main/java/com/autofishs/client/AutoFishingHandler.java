package com.autofishs.client;

import com.autofishs.AutoFishS;
import com.autofishs.AutoFishSConfig;
import com.wdiscute.starcatcher.SCTags;
import com.wdiscute.starcatcher.bobberentity.FishingBobEntity;
import com.wdiscute.starcatcher.minigame.FishingMinigameScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Client-side auto-reel / auto-cast for both the Starcatcher rod and the vanilla rod.
 * <p>
 * Pure client: it only simulates the vanilla use-key click (a normal right-click) at
 * the right moment, so the server handles it exactly as if the player did it.
 * No custom packets, no server-side logic.
 */
public final class AutoFishingHandler
{
    private static final int REEL_COOLDOWN = 12;
    private static final RecastTracker RECAST = new RecastTracker();

    private static int reelCooldown = 0;
    private static Level lastLevel = null;

    // Vanilla FishingHook.DATA_BITING accessor, resolved reflectively (field name differs in prod).
    private static EntityDataAccessor<Boolean> dataBitingAccessor;
    private static boolean vanillaInit = false;

    private AutoFishingHandler() {}

    public static void tick()
    {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null)
        {
            RECAST.reset();
            lastLevel = null;
            return;
        }

        // Reset the state machine when the world changes (dimension switch, world change, server join),
        // so it never acts on a stale session from another world.
        if (mc.level != lastLevel)
        {
            lastLevel = mc.level;
            reelCooldown = 0;
            RECAST.reset();
        }

        if (MinigameAutoHitHandler.tournamentBlocksAutomation())
        {
            RECAST.reset();
            reelCooldown = 0;
            return;
        }

        // Cancel even while a menu is open, including the auto-cast settings screen.
        boolean holdingRod = holdsRod(mc);
        boolean autoCast = holdingRod && AutoFishSConfig.ENABLE_AUTO_CAST.get();
        if (!autoCast) RECAST.reset();

        // Screen guard: only act when no screen is open, or the Starcatcher fishing minigame is open.
        if (mc.screen != null && !(mc.screen instanceof FishingMinigameScreen))
            return;

        boolean inMinigame = mc.screen instanceof FishingMinigameScreen;
        FishingBobEntity starcatcherBobber = findLocalBobber(mc);
        FishingHook vanillaHook = findVanillaHook(mc);

        if (reelCooldown > 0) reelCooldown--;

        // 1. Auto-reel on bite: Starcatcher bobber STATE == 3, or vanilla hook DATA_BITING.
        boolean biting = (starcatcherBobber != null && isStarcatcherBiting(starcatcherBobber))
                || (vanillaHook != null && isVanillaBiting(vanillaHook));
        if (holdingRod && AutoFishSConfig.ENABLE_AUTO_REEL.get() && biting && reelCooldown <= 0)
        {
            KeyMapping.click(mc.options.keyUse.getKey());
            reelCooldown = REEL_COOLDOWN;
        }

        boolean sessionActive = inMinigame || starcatcherBobber != null || vanillaHook != null;
        if (autoCast && RECAST.tick(sessionActive, reelCooldown <= 0))
        {
            KeyMapping.click(mc.options.keyUse.getKey());
            reelCooldown = REEL_COOLDOWN;
        }
    }

    private static FishingBobEntity findLocalBobber(Minecraft mc)
    {
        for (Entity e : mc.level.getEntitiesOfClass(FishingBobEntity.class, mc.player.getBoundingBox().inflate(64.0)))
        {
            if (e instanceof FishingBobEntity fbe && fbe.getOwner() == mc.player)
                return fbe;
        }
        return null;
    }

    private static boolean isStarcatcherBiting(FishingBobEntity bobber)
    {
        // FishHookState.BITING is synced as STATE == 3.
        return bobber.getEntityData().get(FishingBobEntity.STATE) == 3;
    }

    private static FishingHook findVanillaHook(Minecraft mc)
    {
        for (Entity e : mc.level.getEntitiesOfClass(FishingHook.class, mc.player.getBoundingBox().inflate(64.0)))
        {
            if (e instanceof FishingHook hook && hook.getOwner() == mc.player)
                return hook;
        }
        return null;
    }

    private static boolean isVanillaBiting(FishingHook hook)
    {
        EntityDataAccessor<Boolean> accessor = getDataBitingAccessor();
        return accessor != null && Boolean.TRUE.equals(hook.getEntityData().get(accessor));
    }

    /**
     * Locates the private static FishingHook.DATA_BITING accessor by finding the
     * static EntityDataAccessor whose serializer is BOOLEAN. Avoids hardcoding the
     * field name, which differs between dev (named) and production (SRG) mappings.
     */
    private static EntityDataAccessor<Boolean> getDataBitingAccessor()
    {
        if (vanillaInit) return dataBitingAccessor;
        vanillaInit = true;
        try
        {
            for (Field f : FishingHook.class.getDeclaredFields())
            {
                if (Modifier.isStatic(f.getModifiers()) && EntityDataAccessor.class.isAssignableFrom(f.getType()))
                {
                    f.setAccessible(true);
                    Object value = f.get(null);
                    if (value instanceof EntityDataAccessor<?> accessor
                            && accessor.getSerializer() == EntityDataSerializers.BOOLEAN)
                    {
                        dataBitingAccessor = (EntityDataAccessor<Boolean>) accessor;
                        break;
                    }
                }
            }
            if (dataBitingAccessor == null)
            {
                AutoFishS.LOGGER.warn("[AutoFishS] Vanilla FishingHook.DATA_BITING not found, vanilla auto-reel disabled");
            }
        }
        catch (ReflectiveOperationException e)
        {
            AutoFishS.LOGGER.warn("[AutoFishS] Could not resolve FishingHook.DATA_BITING, vanilla auto-reel disabled", e);
        }
        return dataBitingAccessor;
    }

    private static boolean holdsRod(Minecraft mc)
    {
        return mc.player.getMainHandItem().is(SCTags.RODS)
                || mc.player.getOffhandItem().is(SCTags.RODS)
                || mc.player.getMainHandItem().is(Items.FISHING_ROD)
                || mc.player.getOffhandItem().is(Items.FISHING_ROD);
    }
}
