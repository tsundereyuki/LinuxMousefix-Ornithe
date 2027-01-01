package linuxmousefix.mixin;

import linuxmousefix.CursorCentering;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Display.class, remap = false)
public abstract class DisplayMixin {
	// Before the frame is submitted, not after: Wayland compositors without pointer-warp support only
	// move the cursor if the surface has no earlier frame still waiting for the GPU.
	@Inject(method = "update()V", at = @At("HEAD"))
	private static void linuxmousefix$beforeFrame(CallbackInfo ci) {
		CursorCentering.onFrame();
	}
}
