package net.jahus.totemstack;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;

public final class TotemComponents {
	public static int TOTEM_MAX_STACK_SIZE = 16;

	public static final DataComponentMap STACK_16 = DataComponentMap.builder()
			.set(DataComponents.MAX_STACK_SIZE, TOTEM_MAX_STACK_SIZE)
			.build();

	private TotemComponents() {}
}
