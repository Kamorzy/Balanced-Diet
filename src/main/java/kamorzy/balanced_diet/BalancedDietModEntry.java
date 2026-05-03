package kamorzy.balanced_diet;

import kamorzy.balanced_diet.command.BalancedDietTestCommands;
import kamorzy.balanced_diet.event.BalancedDietEvents;
import net.fabricmc.api.ModInitializer;

public class BalancedDietModEntry implements ModInitializer {
	public static final String MOD_ID = "balanced_diet";

	@Override
	public void onInitialize() {
		BalancedDietEvents.register();
		//BalancedDietTestCommands.register();  // TEST COMMANDS
	}
}