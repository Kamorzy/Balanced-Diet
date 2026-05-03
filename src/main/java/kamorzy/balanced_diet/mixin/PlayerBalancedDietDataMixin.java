package kamorzy.balanced_diet.mixin;

import kamorzy.balanced_diet.data.BalancedDietPlayerData;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Mixin(Player.class)
public abstract class PlayerBalancedDietDataMixin implements BalancedDietPlayerData {
    @Unique
    private static final String BALANCED_DIET_INITIALIZED_KEY = "BalancedDietInitialized";

    @Unique
    private static final String BALANCED_DIET_EATEN_FOODS_KEY = "BalancedDietEatenFoods";

    @Unique
    private static final String BALANCED_DIET_LAST_PROCESSED_DAY_KEY = "BalancedDietLastProcessedDay";

    @Unique
    private static final String BALANCED_DIET_MANAGED_ABSORPTION_KEY = "BalancedDietManagedAbsorption";

    @Unique
    private static final String BALANCED_DIET_FOOD_SEPARATOR = "\n";

    @Unique
    private final Set<Identifier> balanceddiet$eatenFoods = new HashSet<>();

    @Unique
    private boolean balanceddiet$initialized = false;

    @Unique
    private int balanceddiet$lastProcessedDay = -1;

    @Unique
    private double balanceddiet$managedAbsorption = 0.0D;

    @Override
    public boolean balanceddiet$isInitialized() {
        return this.balanceddiet$initialized;
    }

    @Override
    public void balanceddiet$setInitialized(boolean initialized) {
        this.balanceddiet$initialized = initialized;
    }

    @Override
    public Set<Identifier> balanceddiet$getEatenFoods() {
        return this.balanceddiet$eatenFoods;
    }

    @Override
    public boolean balanceddiet$addEatenFood(Identifier foodId) {
        return this.balanceddiet$eatenFoods.add(foodId);
    }

    @Override
    public int balanceddiet$getLastProcessedDay() {
        return this.balanceddiet$lastProcessedDay;
    }

    @Override
    public void balanceddiet$setLastProcessedDay(int day) {
        this.balanceddiet$lastProcessedDay = day;
    }

    @Override
    public double balanceddiet$getManagedAbsorption() {
        return this.balanceddiet$managedAbsorption;
    }

    @Override
    public void balanceddiet$setManagedAbsorption(double amount) {
        this.balanceddiet$managedAbsorption = amount;
    }

    @Override
    public void balanceddiet$copyBalancedDietDataFrom(BalancedDietPlayerData oldPlayer) {
        this.balanceddiet$eatenFoods.clear();
        this.balanceddiet$eatenFoods.addAll(oldPlayer.balanceddiet$getEatenFoods());

        this.balanceddiet$lastProcessedDay = oldPlayer.balanceddiet$getLastProcessedDay();
        this.balanceddiet$managedAbsorption = oldPlayer.balanceddiet$getManagedAbsorption();
        this.balanceddiet$initialized = oldPlayer.balanceddiet$isInitialized();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void balanceddiet$saveBalancedDietData(ValueOutput output, CallbackInfo ci) {
        String eatenFoodsString = this.balanceddiet$eatenFoods
                .stream()
                .map(Identifier::toString)
                .sorted()
                .collect(Collectors.joining(BALANCED_DIET_FOOD_SEPARATOR));

        output.putInt(BALANCED_DIET_INITIALIZED_KEY, this.balanceddiet$initialized ? 1 : 0);
        output.putString(BALANCED_DIET_EATEN_FOODS_KEY, eatenFoodsString);
        output.putInt(BALANCED_DIET_LAST_PROCESSED_DAY_KEY, this.balanceddiet$lastProcessedDay);
        output.putString(
                BALANCED_DIET_MANAGED_ABSORPTION_KEY,
                Double.toString(this.balanceddiet$managedAbsorption)
        );
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void balanceddiet$readBalancedDietData(ValueInput input, CallbackInfo ci) {
        this.balanceddiet$eatenFoods.clear();

        String eatenFoodsString = input.getString(BALANCED_DIET_EATEN_FOODS_KEY).orElse("");

        if (!eatenFoodsString.isBlank()) {
            Arrays.stream(eatenFoodsString.split(BALANCED_DIET_FOOD_SEPARATOR))
                    .map(String::trim)
                    .filter(foodIdString -> !foodIdString.isEmpty())
                    .forEach(foodIdString -> {
                        Identifier foodId = Identifier.tryParse(foodIdString);

                        if (foodId != null) {
                            this.balanceddiet$eatenFoods.add(foodId);
                        }
                    });
        }

        String managedAbsorptionString = input
                .getString(BALANCED_DIET_MANAGED_ABSORPTION_KEY)
                .orElse("0.0");

        try {
            this.balanceddiet$managedAbsorption = Double.parseDouble(managedAbsorptionString);
        } catch (NumberFormatException exception) {
            this.balanceddiet$managedAbsorption = 0.0D;
        }

        this.balanceddiet$initialized = input
                .getInt(BALANCED_DIET_INITIALIZED_KEY)
                .orElse(0) == 1;
    }
}