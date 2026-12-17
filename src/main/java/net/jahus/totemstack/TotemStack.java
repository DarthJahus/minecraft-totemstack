package net.jahus.totemstack;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(TotemStack.MOD_ID)
public class TotemStack {
	public static int TOTEM_MAX_STACK_SIZE = 16;

	public static final String MOD_ID = "totemstack";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public TotemStack(IEventBus modBus) {
		modBus.addListener(this::onModifyDefaultComponents);
	}

	private void onModifyDefaultComponents(ModifyDefaultComponentsEvent event) {
		event.modify(Items.TOTEM_OF_UNDYING, (components, context, item) ->
				components.set(DataComponents.MAX_STACK_SIZE, TOTEM_MAX_STACK_SIZE));
		LOGGER.info("Totems of undying are now stackable (%d)!".formatted(TOTEM_MAX_STACK_SIZE));
	}
}
