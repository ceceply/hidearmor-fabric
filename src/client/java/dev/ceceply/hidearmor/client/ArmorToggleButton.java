package dev.ceceply.hidearmor.client;

import dev.ceceply.hidearmor.ArmorVisibility;
import dev.ceceply.hidearmor.HideArmorMod;
import dev.ceceply.hidearmor.HideArmorState;
import dev.ceceply.hidearmor.ToggleArmorPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/** 12x12 inventory button that asks the server to flip the armor-hidden flag. */
public class ArmorToggleButton extends AbstractButton {
	public static final int SIZE = 12;
	private final Player player;
	private boolean lastHidden;

	public ArmorToggleButton(int x, int y, Player player) {
		super(x, y, SIZE, SIZE, CommonComponents.EMPTY);
		this.player = player;
		refresh();
	}

	/** Re-reads state: the button only shows while armor is worn, or while armor is hidden (so it can be undone). */
	public void refresh() {
		boolean hidden = HideArmorState.isHidden(this.player);
		this.visible = hidden || ArmorVisibility.wearsHideableArmor(this.player);
		this.lastHidden = hidden;
		setTooltip(Tooltip.create(Component.translatable(hidden ? "hide_armor.tooltip.hidden" : "hide_armor.tooltip.visible")));
	}

	@Override
	public void onPress(InputWithModifiers input) {
		ClientPlayNetworking.send(new ToggleArmorPayload());
	}

	// AbstractButton's abstract draw method has a different signature on 26.3 and 26.4. Both are defined
	// (deliberately without @Override) so the same source compiles and runs on either version.
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		draw(graphics);
	}

	protected void extractContents(GuiGraphicsExtractor graphics) {
		draw(graphics);
	}

	private void draw(GuiGraphicsExtractor graphics) {
		String name = "toggle_" + (this.lastHidden ? "hidden" : "visible") + ((isHovered() || isFocused()) ? "_hover" : "");
		ClientCompat.blitSprite(graphics, Identifier.fromNamespaceAndPath(HideArmorMod.MOD_ID, name), getX(), getY(), this.width, this.height);
	}

	@Override
	protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput output) {
		defaultButtonNarrationText(output);
	}
}
