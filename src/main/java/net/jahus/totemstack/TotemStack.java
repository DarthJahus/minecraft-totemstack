package net.jahus.totemstack;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;

import org.slf4j.LoggerFactory;
import org.slf4j.Logger;


public class TotemStack implements ModInitializer {

	public static int TOTEM_MAX_STACK_SIZE = 16;

	public static final String MOD_ID = "totemstack";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		DefaultItemComponentEvents.MODIFY.register(context ->
			context.modify(Items.TOTEM_OF_UNDYING, builder ->
				builder.set(DataComponents.MAX_STACK_SIZE, TOTEM_MAX_STACK_SIZE)
			)
		);

		LOGGER.info("Totems of undying are now stackable (%d)!".formatted(TOTEM_MAX_STACK_SIZE));
	}
}
