package linuxmousefix.mixin;

import linuxmousefix.CursorCentering;
import org.lwjgl.input.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Targets LWJGL rather than Minecraft because LWJGL is not obfuscated, so the same jar works with
// both Ornithe's and Legacy Fabric's intermediary mappings.
@Mixin(value = Mouse.class, remap = false)
public abstract class MouseMixin {
	@Unique
	private static boolean linuxmousefix$wasGrabbed;

	@Inject(method = "setGrabbed", at = @At("HEAD"))
	private static void linuxmousefix$beforeSetGrabbed(boolean grab, CallbackInfo ci) {
		linuxmousefix$wasGrabbed = Mouse.isGrabbed();
		if (grab && !linuxmousefix$wasGrabbed) {
			CursorCentering.onGrab();
		}
	}

	@Inject(method = "setGrabbed", at = @At("RETURN"))
	private static void linuxmousefix$afterSetGrabbed(boolean grab, CallbackInfo ci) {
		if (!grab && linuxmousefix$wasGrabbed) {
			CursorCentering.onRelease();
		}
	}
}
