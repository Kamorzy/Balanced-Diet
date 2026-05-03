package kamorzy.balanced_diet.food;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public final class BalancedDietFoods {
    public static final Item[] VANILLA_BALANCED_DIET_FOODS = new Item[] {
            Items.APPLE,
            Items.BAKED_POTATO,
            Items.BEETROOT,
            Items.BEETROOT_SOUP,
            Items.BREAD,
            Items.CARROT,
            Items.CHORUS_FRUIT,

            Items.COOKED_BEEF,
            Items.COOKED_CHICKEN,
            Items.COOKED_COD,
            Items.COOKED_MUTTON,
            Items.COOKED_PORKCHOP,
            Items.COOKED_RABBIT,
            Items.COOKED_SALMON,

            Items.COOKIE,
            Items.DRIED_KELP,
            Items.ENCHANTED_GOLDEN_APPLE,
            Items.GLOW_BERRIES,
            Items.GOLDEN_APPLE,
            Items.GOLDEN_CARROT,
            Items.HONEY_BOTTLE,
            Items.MELON_SLICE,
            Items.MUSHROOM_STEW,
            Items.POISONOUS_POTATO,
            Items.POTATO,
            Items.PUFFERFISH,
            Items.PUMPKIN_PIE,
            Items.RABBIT_STEW,

            Items.BEEF,
            Items.CHICKEN,
            Items.COD,
            Items.MUTTON,
            Items.PORKCHOP,
            Items.RABBIT,
            Items.SALMON,

            Items.ROTTEN_FLESH,
            Items.SPIDER_EYE,
            Items.SUSPICIOUS_STEW,
            Items.SWEET_BERRIES,
            Items.TROPICAL_FISH
    };

    public static final Set<Identifier> VANILLA_BALANCED_DIET_FOOD_IDS = Arrays.stream(VANILLA_BALANCED_DIET_FOODS)
            .map(BuiltInRegistries.ITEM::getKey)
            .collect(Collectors.toUnmodifiableSet());

    private BalancedDietFoods() {
    }

    public static boolean isBalancedDietFood(Identifier foodId) {
        return VANILLA_BALANCED_DIET_FOOD_IDS.contains(foodId);
    }

    public static int getTotalFoodCount() {
        return VANILLA_BALANCED_DIET_FOODS.length;
    }
}