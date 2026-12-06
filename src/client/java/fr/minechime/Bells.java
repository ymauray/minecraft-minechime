package fr.minechime;

import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Joue une série de coups de cloche espacés, sans bloquer le jeu. */
public final class Bells {
	private int strikesLeft = 0;
	private int interval = 0;
	private int cooldown = 0;
	private float pitch = 1.0F;

	public void ring(int strikes, int ticksBetween, float pitch) {
		this.strikesLeft = strikes;
		this.interval = ticksBetween;
		this.pitch = pitch;
		this.cooldown = 0;
	}

	public void stop() {
		strikesLeft = 0;
	}

	public void tick(Minecraft mc) {
		if (strikesLeft > 0 && --cooldown <= 0) {
			mc.level.playLocalSound(mc.player, SoundEvents.BELL_BLOCK, SoundSource.AMBIENT, 2.0F, pitch);
			strikesLeft--;
			cooldown = interval;
		}
	}
}
