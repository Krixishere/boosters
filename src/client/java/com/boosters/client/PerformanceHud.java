package com.boosters.client;

import com.boosters.BoostersConfig;
import com.boosters.HudPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;

import java.util.List;
import java.util.Locale;

/**
 * Text of the small FPS and server lag counter. In singleplayer the server's tick time is known;
 * for other servers the tick rate is estimated from how fast the game time they send moves on.
 */
public final class PerformanceHud {

	public static final int MARGIN = 4;
	public static final int LINE_HEIGHT = 10;
	public static final int COLOR = 0xFFFFFFFF;

	private static final double NANOS_PER_SECOND = 1.0E9;
	private static final double MIN_SAMPLE_SECONDS = 0.5;
	private static final double SMOOTHING = 0.5;

	private static long lastGameTime;
	private static long lastPacketNanos;
	/** Negative until two time packets have arrived. */
	private static double serverTps = -1.0;

	private PerformanceHud() {
	}

	public static void onServerTime(long gameTime) {
		onServerTime(gameTime, System.nanoTime());
	}

	static void onServerTime(long gameTime, long nanos) {
		double seconds = (nanos - lastPacketNanos) / NANOS_PER_SECOND;
		if (lastPacketNanos != 0L && seconds < MIN_SAMPLE_SECONDS) {
			return;
		}
		if (lastPacketNanos != 0L && gameTime >= lastGameTime) {
			double tps = Math.min(20.0, (gameTime - lastGameTime) / seconds);
			serverTps = serverTps < 0.0 ? tps : serverTps + (tps - serverTps) * SMOOTHING;
		}
		lastGameTime = gameTime;
		lastPacketNanos = nanos;
	}

	static void reset() {
		lastPacketNanos = 0L;
		serverTps = -1.0;
	}

	public static boolean isVisible(Minecraft client) {
		return BoostersConfig.get().showHud && client.level != null;
	}

	public static List<String> lines(Minecraft client) {
		String fps = client.getFps() + " FPS";
		IntegratedServer server = client.getSingleplayerServer();
		if (server != null) {
			return List.of(fps, String.format(Locale.ROOT, "%.1f ms/tick", server.getAverageTickTimeNanos() / 1.0E6));
		}
		return serverTps < 0.0 ? List.of(fps) : List.of(fps, String.format(Locale.ROOT, "%.1f TPS", serverTps));
	}

	public static int x(int screenWidth, int textWidth) {
		return BoostersConfig.get().hudPosition.isRight() ? screenWidth - textWidth - MARGIN : MARGIN;
	}

	public static int y(int screenHeight, int line, int lineCount) {
		HudPosition position = BoostersConfig.get().hudPosition;
		int top = position.isBottom() ? screenHeight - lineCount * LINE_HEIGHT - MARGIN : MARGIN;
		return top + line * LINE_HEIGHT;
	}
}
