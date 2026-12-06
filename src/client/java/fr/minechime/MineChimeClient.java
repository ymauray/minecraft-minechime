package fr.minechime;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/**
 * Fait sonner une cloche aux heures choisies de l'horloge de 20 minutes
 * (celle de JourneyMap), autant de coups que l'heure : 9 coups à 09:00, 10 à 10:00.
 * Un jour dure 24000 ticks = 20 min, 20 ticks par seconde,
 * donc HH:00 = HH * 60 * 20 ticks (09:00 = 10800, 10:00 = 12000).
 *
 * Ajoute aussi la commande /timer (voir {@link Timers}).
 */
public class MineChimeClient implements ClientModInitializer {
	private static final long TICKS_PER_DAY = 24000L;
	private static final int[] CHIME_HOURS = {9, 10};   // heures de l'horloge de 20 min
	private static final int TICKS_BETWEEN_STRIKES = 40; // 2 secondes entre chaque coup
	private static final long MAX_NATURAL_STEP = 100L;  // au-delà, c'est un /time set : on ne sonne pas

	private final Bells bells = new Bells();
	private final Timers timers = new Timers(bells);
	private long previousTime = -1L;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> timers.register(dispatcher));
	}

	private void onTick(Minecraft mc) {
		if (mc.level == null || mc.player == null) {
			previousTime = -1L;
			bells.stop();
			timers.clear();
			return;
		}
		if (mc.isPaused()) {
			return;
		}

		long now = Math.floorMod(mc.level.getOverworldClockTime(), TICKS_PER_DAY);
		if (previousTime >= 0) {
			for (int hour : CHIME_HOURS) {
				if (crossed(previousTime, now, hour * 60L * 20L)) {
					bells.ring(hour, TICKS_BETWEEN_STRIKES, 0.7F);
				}
			}
		}
		previousTime = now;

		timers.tick(mc);
		bells.tick(mc);
	}

	private static boolean crossed(long before, long after, long chimeTime) {
		long step = Math.floorMod(after - before, TICKS_PER_DAY);
		if (step == 0 || step > MAX_NATURAL_STEP) {
			return false;
		}
		long sinceChime = Math.floorMod(after - chimeTime, TICKS_PER_DAY);
		return sinceChime < step;
	}
}
