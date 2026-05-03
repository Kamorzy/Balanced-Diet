package kamorzy.balanced_diet.health;

import kamorzy.balanced_diet.BalancedDietModEntry;
import kamorzy.balanced_diet.data.BalancedDietPlayerData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class BalancedDietHealthManager {
    private static final Identifier BALANCED_DIET_HEALTH_PENALTY_ID =
            Identifier.fromNamespaceAndPath(BalancedDietModEntry.MOD_ID, "daily_food_variety_health_penalty");

    private static final Identifier BALANCED_DIET_ABSORPTION_CAP_ID =
            Identifier.fromNamespaceAndPath(BalancedDietModEntry.MOD_ID, "daily_food_variety_absorption_cap");

    /*
     * 18 health = 9 hearts.
     * With no variety, the player has:
     * 1 red heart + 9 yellow hearts.
     */
    private static final double MAX_HEALTH_PENALTY = 18.0D;

    private BalancedDietHealthManager() {
    }

    public static void applyDailyPenalty(ServerPlayer player, int day) {
        BalancedDietPlayerData data = (BalancedDietPlayerData) player;

        if (data.balanceddiet$getLastProcessedDay() == day) {
            return;
        }

        data.balanceddiet$setLastProcessedDay(day);

        /*
         * At dawn, refresh yellow absorption hearts.
         */
        recalculate(player, true);
    }

    public static void updateAfterNewFood(ServerPlayer player) {
        /*
         * Eating a new food should immediately restore red max health
         * if the player crossed a breakpoint.
         *
         * It should NOT refill yellow hearts during the day.
         */
        recalculate(player, false);
    }

    public static void reapplyPenaltyAndGrantAbsorption(ServerPlayer player) {
        /*
         * Used after respawn/copying player data.
         * Reapply the attribute modifiers, but do not grant free absorption.
         */
        recalculate(player, true);
    }

    private static void recalculate(ServerPlayer player, boolean replenishAbsorption) {
        BalancedDietPlayerData data = (BalancedDietPlayerData) player;

        AttributeInstance maxHealth = player.getAttribute(Attributes.MAX_HEALTH);
        AttributeInstance maxAbsorption = player.getAttribute(Attributes.MAX_ABSORPTION);

        if (maxHealth == null || maxAbsorption == null) {
            return;
        }

        double oldManagedAbsorption = data.balanceddiet$getManagedAbsorption();
        float currentAbsorption = player.getAbsorptionAmount();

        /*
         * Minecraft stores absorption as one shared number.
         * This tries to preserve absorption from other sources while managing
         * the portion this mod gave.
         */
        double managedAbsorptionRemaining = Math.min(currentAbsorption, oldManagedAbsorption);
        double nonManagedAbsorption = Math.max(0.0D, currentAbsorption - oldManagedAbsorption);

        removeOldModifiers(maxHealth, maxAbsorption);

        double newPenalty = calculatePenalty(data.balanceddiet$getEatenFoods().size());

        if (newPenalty > 0.0D && maxHealth.getValue() - newPenalty > 0) {
            maxHealth.addPermanentModifier(new AttributeModifier(
                    BALANCED_DIET_HEALTH_PENALTY_ID,
                    -newPenalty,
                    AttributeModifier.Operation.ADD_VALUE
            ));

            maxAbsorption.addPermanentModifier(new AttributeModifier(
                    BALANCED_DIET_ABSORPTION_CAP_ID,
                    newPenalty,
                    AttributeModifier.Operation.ADD_VALUE
            ));
        }

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }

        double newManagedAbsorption;

        if (replenishAbsorption) {
            newManagedAbsorption = newPenalty;
        } else {
            newManagedAbsorption = Math.min(managedAbsorptionRemaining, newPenalty);
        }

        double newTotalAbsorption = nonManagedAbsorption + newManagedAbsorption;

        player.setAbsorptionAmount((float) newTotalAbsorption);
        data.balanceddiet$setManagedAbsorption(newManagedAbsorption);
    }

    private static void removeOldModifiers(AttributeInstance maxHealth, AttributeInstance maxAbsorption) {
        maxHealth.removeModifier(BALANCED_DIET_HEALTH_PENALTY_ID);
        maxAbsorption.removeModifier(BALANCED_DIET_ABSORPTION_CAP_ID);
    }

    private static double calculatePenalty(int uniqueFoods) {
        int clampedFoods = Math.min(uniqueFoods, 40);

        /*
         * Progression:
         *
         * 0 foods   -> 9-heart penalty
         * 4 foods   -> 8-heart penalty
         * 8 foods   -> 7-heart penalty
         * 12 foods  -> 6-heart penalty
         * 16 foods  -> 5-heart penalty
         * 20 foods  -> 4-heart penalty
         * 24 foods  -> 3-heart penalty
         * 28 foods  -> 2-heart penalty
         * 34 foods  -> 1-heart penalty
         * 40 foods  -> 0-heart penalty
         *
         * First 7 restored hearts require 4 foods each.
         * Last 2 restored hearts require 6 foods each.
         */
        int firstSevenHearts = Math.min(clampedFoods / 4, 7);

        int foodsAfterFirstSevenHearts = Math.max(0, clampedFoods - 28);
        int lastTwoHearts = Math.min(foodsAfterFirstSevenHearts / 6, 2);

        int restoredHearts = firstSevenHearts + lastTwoHearts;

        double restoredHealth = restoredHearts * 2.0D;

        return Math.max(0.0D, MAX_HEALTH_PENALTY - restoredHealth);
    }
}