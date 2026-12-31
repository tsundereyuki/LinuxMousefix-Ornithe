package linuxmousefix;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

/**
 * When a GUI opens, the game asks for the cursor to be centered and then releases it. LWJGL moves
 * the cursor while it is still grabbed, and on Linux that move can get lost, leaving the cursor
 * where it was before it was grabbed.
 *
 * <p>A move made right after the release can get lost too, and LWJGL reports the requested position
 * either way. So the move is repeated for a few frames, and the first real mouse movement, which
 * reveals where the cursor actually is, is used to check that it worked.
 */
public final class CursorCentering {
	private static final int REPEAT_FRAMES = 2;
	private static final int MAX_CORRECTIONS = 5;

	private static int grabX;
	private static int grabY;
	private static int repeatsLeft;
	private static int correctionsLeft;

	private CursorCentering() {
	}

	public static void onGrab() {
		grabX = Mouse.getX();
		grabY = Mouse.getY();
		repeatsLeft = 0;
		correctionsLeft = 0;
	}

	public static void onRelease() {
		if (center()) {
			repeatsLeft = REPEAT_FRAMES;
			correctionsLeft = MAX_CORRECTIONS;
		}
	}

	public static void onFrame() {
		if (correctionsLeft == 0) {
			return;
		}

		int x = Mouse.getX();
		int y = Mouse.getY();
		int centerX = Display.getWidth() / 2;
		int centerY = Display.getHeight() / 2;

		if (x == centerX && y == centerY) {
			if (repeatsLeft > 0) {
				repeatsLeft--;
				center();
			}
		} else if (distanceSq(x, y, grabX, grabY) < distanceSq(x, y, centerX, centerY)) {
			// The cursor is still where it was grabbed, so the move got lost.
			correctionsLeft--;
			center();
		} else {
			// The user is moving the cursor away from the center.
			correctionsLeft = 0;
		}
	}

	private static boolean center() {
		// Without the focus check, alt-tabbing out would pull the cursor back to the game.
		if (!Mouse.isCreated() || !Display.isActive()) {
			correctionsLeft = 0;
			return false;
		}
		Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
		return true;
	}

	private static long distanceSq(int x1, int y1, int x2, int y2) {
		long dx = x1 - x2;
		long dy = y1 - y2;
		return dx * dx + dy * dy;
	}
}
