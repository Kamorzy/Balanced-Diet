package kamorzy.balanced_diet.event;

import kamorzy.balanced_diet.data.BalancedDietPlayerData;
import kamorzy.balanced_diet.health.BalancedDietHealthManager;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.clock.WorldClock;
import net.minecraft.world.clock.WorldClocks;

public final class BalancedDietEvents {
    private static final long TICKS_PER_DAY = 24000L;

    /*
     * Time-of-day window, not game time.
     *
     * 0 is morning/day start.
     * 20 ticks = one second
     */
    private static final long MORNING_REFILL_START_TICK = 20L;
    private static final long MORNING_REFILL_WINDOW_TICKS = 10L;

    private BalancedDietEvents() {
    }

    public static void register() {
        ServerPlayerEvents.COPY_FROM.register((oldPlayer, newPlayer, alive) -> {
            ((BalancedDietPlayerData) newPlayer).balanceddiet$copyBalancedDietDataFrom(
                    (BalancedDietPlayerData) oldPlayer
            );
        });

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            BalancedDietHealthManager.reapplyPenaltyAndGrantAbsorption(newPlayer);
        });

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            BalancedDietPlayerData data = (BalancedDietPlayerData) handler.player;

            if (data.balanceddiet$isInitialized()) {
                return;
            }

            data.balanceddiet$setInitialized(true);
            BalancedDietHealthManager.reapplyPenaltyAndGrantAbsorption(handler.player);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> {
            Holder<WorldClock> overworldClock = server
                    .registryAccess()
                    .lookupOrThrow(Registries.WORLD_CLOCK)
                    .getOrThrow(WorldClocks.OVERWORLD);

            long clockTime = server.clockManager().getTotalTicks(overworldClock);

            /*
             * This is the equivalent of "minecraft:day time":
             * current tick inside the 24000-tick day cycle.
             */
            long dayTime = Math.floorMod(clockTime, TICKS_PER_DAY);

            boolean isMorningRefillWindow =
                    dayTime >= MORNING_REFILL_START_TICK
                            && dayTime < MORNING_REFILL_START_TICK + MORNING_REFILL_WINDOW_TICKS;

            if (!isMorningRefillWindow) {
                return;
            }

            /*
             * Still use total clock time to know which day was processed,
             * otherwise the same morning window would refill every tick.
             */
            int day = (int) Math.floorDiv(clockTime, TICKS_PER_DAY);

            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                BalancedDietHealthManager.applyDailyPenalty(player, day);
            }
        });
    }
}