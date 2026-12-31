package linuxmousefix.mixin;

import linuxmousefix.CursorCentering;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Display.class, remap = false)
public abstract class DisplayMixin {
	@Inject(method = "update()V", at = @At("RETURN"))
	private static void linuxmousefix$afterFrame(CallbackInfo ci) {
		CursorCentering.onFrame();
	}
}
