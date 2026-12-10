package de.kxmischesdomi.portal_accessibility.mixin;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
//? if >=26.2 {
import net.minecraft.client.gui.Gui;
//?} else {
/*import net.minecraft.client.Minecraft;
*///?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {

	// Vanilla closes a screen that is not allowed in a portal inside this method, which has had three names;
	// stonecutter.gradle.kts swaps the one written here for the node's
	@Redirect(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;closeContainer()V"))
	private void portal_accessibility$keepContainerOpen(LocalPlayer instance) {
	}

	//? if >=26.2 {
	@Redirect(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private void portal_accessibility$keepScreenOpen(Gui instance, Screen screen) {
	}
	//?} else {
	/*@Redirect(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V"))
	private void portal_accessibility$keepScreenOpen(Minecraft instance, Screen screen) {
	}
	*///?}

}
