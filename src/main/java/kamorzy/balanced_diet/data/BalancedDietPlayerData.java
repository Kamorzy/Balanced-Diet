package kamorzy.balanced_diet.data;

import net.minecraft.resources.Identifier;

import java.util.Set;

public interface BalancedDietPlayerData {
    Set<Identifier> balanceddiet$getEatenFoods();

    boolean balanceddiet$addEatenFood(Identifier foodId);

    int balanceddiet$getLastProcessedDay();

    void balanceddiet$setLastProcessedDay(int day);

    double balanceddiet$getManagedAbsorption();

    void balanceddiet$setManagedAbsorption(double amount);

    boolean balanceddiet$isInitialized();

    void balanceddiet$setInitialized(boolean initialized);

    void balanceddiet$copyBalancedDietDataFrom(BalancedDietPlayerData oldPlayer);
}