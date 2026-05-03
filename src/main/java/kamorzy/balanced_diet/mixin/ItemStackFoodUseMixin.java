package kamorzy.balanced_diet.mixin;

import kamorzy.balanced_diet.data.BalancedDietPlayerData;
import kamorzy.balanced_diet.food.BalancedDietFoods;
import kamorzy.balanced_diet.health.BalancedDietHealthManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackFoodUseMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD"))
    private void balanceddiet$onFinishUsingItem(
            Level level,
            LivingEntity livingEntity,
            CallbackInfoReturnable<ItemStack> cir
    ) {
        if (level.isClientSide()) {
            return;
        }

        if (!(livingEntity instanceof ServerPlayer player)) {
            return;
        }

        ItemStack stack = (ItemStack) (Object) this;

        if (!stack.has(DataComponents.FOOD)) {
            return;
        }

        Identifier foodId = BuiltInRegistries.ITEM.getKey(stack.getItem());

        if (!BalancedDietFoods.isBalancedDietFood(foodId)) {
            return;
        }

        boolean wasNewFood = ((BalancedDietPlayerData) player).balanceddiet$addEatenFood(foodId);

        if (wasNewFood) {
            BalancedDietHealthManager.updateAfterNewFood(player);
        }
    }
}