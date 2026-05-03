package kamorzy.balanced_diet.command;

import com.mojang.brigadier.Command;
import kamorzy.balanced_diet.BalancedDietModEntry;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.food.FoodData;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

// TEST ONLY

public final class BalancedDietTestCommands {
    private static final Item[] VANILLA_TEST_FOODS = new Item[] {
            Items.APPLE,
            Items.BREAD,
            Items.CARROT,
            Items.POTATO,
            Items.BAKED_POTATO,
            Items.POISONOUS_POTATO,
            Items.BEETROOT,
            Items.BEETROOT_SOUP,
            Items.MUSHROOM_STEW,
            Items.SUSPICIOUS_STEW,
            Items.RABBIT_STEW,

            Items.MELON_SLICE,
            Items.SWEET_BERRIES,
            Items.GLOW_BERRIES,
            Items.CHORUS_FRUIT,
            Items.DRIED_KELP,

            Items.PORKCHOP,
            Items.COOKED_PORKCHOP,
            Items.BEEF,
            Items.COOKED_BEEF,
            Items.CHICKEN,
            Items.COOKED_CHICKEN,
            Items.MUTTON,
            Items.COOKED_MUTTON,
            Items.RABBIT,
            Items.COOKED_RABBIT,

            Items.COD,
            Items.COOKED_COD,
            Items.SALMON,
            Items.COOKED_SALMON,
            Items.TROPICAL_FISH,
            Items.PUFFERFISH,

            Items.ROTTEN_FLESH,
            Items.SPIDER_EYE,

            Items.COOKIE,
            Items.PUMPKIN_PIE,
            Items.HONEY_BOTTLE,

            Items.GOLDEN_APPLE,
            Items.ENCHANTED_GOLDEN_APPLE,
            Items.GOLDEN_CARROT
    };

    private BalancedDietTestCommands() {
    }

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal(BalancedDietModEntry.MOD_ID)
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(Commands.literal("test_drop_foods")
                            .executes(BalancedDietTestCommands::dropTestFoods))
                    .then(Commands.literal("test_drain_hunger")
                            .executes(BalancedDietTestCommands::drainHunger)));
        });
    }

    private static int drainHunger(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();

        FoodData foodData = player.getFoodData();
        foodData.setFoodLevel(1);
        foodData.setSaturation(0.0F);

        context.getSource().sendSuccess(
                () -> Component.literal("Drained hunger and saturation."),
                true
        );

        return Command.SINGLE_SUCCESS;
    }

    private static int dropTestFoods(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        ServerLevel level = player.level();

        int dropped = 0;

        for (Item food : VANILLA_TEST_FOODS) {
            ItemStack stack = new ItemStack(food);

            ItemEntity itemEntity = new ItemEntity(
                    level,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    stack
            );

            itemEntity.setDefaultPickUpDelay();
            level.addFreshEntity(itemEntity);

            dropped++;
        }

        int finalDropped = dropped;

        context.getSource().sendSuccess(
                () -> Component.literal("Dropped " + finalDropped + " Balanced Diet test foods."),
                true
        );

        return Command.SINGLE_SUCCESS;
    }
}