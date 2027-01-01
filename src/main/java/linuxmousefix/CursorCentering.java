package linuxmousefix;

import java.lang.reflect.Field;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

/**
 * When a GUI opens, the game asks for the cursor to be centered and then releases it. LWJGL moves
 * the cursor while it is still grabbed, and on Linux that move can get lost, leaving the cursor
 * where it was before it was grabbed.
 *
 * <p>A move made after the release can get lost too, depending on when the compositor handles it,
 * and LWJGL reports the requested position either way. So the move is repeated for a short while,
 * until the first mouse movement reveals where the cursor actually is. If it is not near the center,
 * the cursor is moved again.
 */
public final class CursorCentering {
	private static final long OPEN_REPEAT_NANOS = 150_000_000L;
	private static final long CORRECTION_REPEAT_NANOS = 50_000_000L;
	private static final long REPEAT_INTERVAL_NANOS = 15_000_000L;
	private static final int MAX_CORRECTIONS = 5;

	private static int grabX;
	private static int grabY;
	/** Whether the cursor was asked to move, but is not known to have done so. */
	private static boolean unverified;
	private static int correctionsLeft;
	private static long repeatUntil;
	private static long lastMove;
	private static Boolean stockLwjgl;

	private CursorCentering() {
	}

	public static void onGrab() {
		// If the last move was never verified, the reported position can't be trusted. This happens
		// when a server closes a GUI and opens another one right away.
		if (!unverified) {
			grabX = Mouse.getX();
			grabY = Mouse.getY();
		}
	}

	public static void onRelease() {
		// Without the focus check, alt-tabbing out would pull the cursor back to the game.
		if (Mouse.isCreated() && Display.isActive()) {
			if (isStockLwjgl()) {
				// It talks to X11, where moves are reliable and repeating them gets in the way of the
				// user moving the mouse.
				move(System.nanoTime());
				return;
			}
			unverified = true;
			correctionsLeft = MAX_CORRECTIONS;
			center(OPEN_REPEAT_NANOS);
		}
	}

	public static void onFrame() {
		if (!unverified || !Mouse.isCreated() || Mouse.isGrabbed()) {
			return;
		}
		if (!Display.isActive()) {
			unverified = false;
			return;
		}

		int x = Mouse.getX();
		int y = Mouse.getY();
		// While the mouse has not been moved, the requested position is reported.
		boolean moved = x != Display.getWidth() / 2 || y != Display.getHeight() / 2;
		if (moved && !isMoveLost(x, y)) {
			unverified = false;
			return;
		}

		long now = System.nanoTime();
		if (now - repeatUntil < 0) {
			if (now - lastMove >= REPEAT_INTERVAL_NANOS) {
				move(now);
			}
		} else if (moved) {
			if (correctionsLeft > 0) {
				correctionsLeft--;
				center(CORRECTION_REPEAT_NANOS);
			} else {
				unverified = false;
			}
		}
	}

	/** Whether LWJGL 2's own Linux backend is in use, rather than a replacement such as Pylon's. */
	private static boolean isStockLwjgl() {
		if (stockLwjgl == null) {
			try {
				Field implementation = Mouse.class.getDeclaredField("implementation");
				implementation.setAccessible(true);
				stockLwjgl = implementation.get(null).getClass().getName().equals("org.lwjgl.opengl.LinuxDisplay");
			} catch (ReflectiveOperationException e) {
				stockLwjgl = false;
			}
		}
		return stockLwjgl;
	}

	private static boolean isMoveLost(int x, int y) {
		int centerX = Display.getWidth() / 2;
		int centerY = Display.getHeight() / 2;
		long fromCenter = distanceSq(x, y, centerX, centerY);
		// This is the first movement since the cursor was centered, so it can't have gone far.
		long limit = Display.getHeight() / 8;
		return fromCenter > limit * limit || distanceSq(x, y, grabX, grabY) < fromCenter;
	}

	private static void center(long repeatNanos) {
		long now = System.nanoTime();
		repeatUntil = now + repeatNanos;
		move(now);
	}

	private static void move(long now) {
		lastMove = now;
		Mouse.setCursorPosition(Display.getWidth() / 2, Display.getHeight() / 2);
	}

	private static long distanceSq(int x1, int y1, int x2, int y2) {
		long dx = x1 - x2;
		long dy = y1 - y2;
		return dx * dx + dy * dy;
	}
}
