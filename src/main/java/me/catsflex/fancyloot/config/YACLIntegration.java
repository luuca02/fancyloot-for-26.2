package me.catsflex.fancyloot.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import me.catsflex.fancyloot.util.ItemRenderMode;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class YACLIntegration {
	public static Screen createScreen(Screen parent) {
		var config = ModConfiguration.getInstance();
		
		return YetAnotherConfigLib.createBuilder()
			.title(Component.translatable("config.fancyloot.title"))
			
			// 'General' category
			.category(ConfigCategory.createBuilder().name(Component.translatable("config.fancyloot.category.general"))
				
				// 'Enabled' option
				.option(Option.<Boolean>createBuilder()
					.name(Component.translatable("config.fancyloot.option.enabled.name"))
					.description(OptionDescription.of(Component.translatable("config.fancyloot.option.enabled.description")))
					.binding(ModConfiguration.DEF_IS_ENABLED, () -> config.isEnabled, v -> config.isEnabled = v)
					.controller(TickBoxControllerBuilder::create)
					.build())
				
				// 'Item Render Mode' option
				.option(Option.<ItemRenderMode>createBuilder()
					.name(Component.translatable("config.fancyloot.option.item_render_mode.name"))
					.description(OptionDescription.of(Component.translatable("config.fancyloot.option.item_render_mode.description")))
					.binding(ModConfiguration.DEF_ITEM_RENDER_MODE, () -> config.itemRenderMode, v -> config.itemRenderMode = v)
					.controller(opt -> EnumControllerBuilder.create(opt)
						.enumClass(ItemRenderMode.class)
						.formatValue(val -> Component.translatable("enum.fancyloot.item_render_mode." + val.name().toLowerCase()))
					)
					.build())
				
				.build())
			.save(config::save)
			.build()
			.generateScreen(parent);
	}
}
