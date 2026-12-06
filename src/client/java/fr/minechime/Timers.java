package fr.minechime;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Minuteurs : /timer 5m [message], /timer list, /timer stop.
 * Le temps est compté en ticks de jeu (20 par seconde) et s'arrête quand le jeu est en pause,
 * comme le délai de reproduction des animaux.
 */
public final class Timers {
	private static final Pattern DURATION = Pattern.compile("(?:(\\d+)h)?(?:(\\d+)m)?(?:(\\d+)s)?");

	private record Timer(long endTick, long totalTicks, String label) {}

	private final Bells bells;
	private final List<Timer> timers = new ArrayList<>();
	private long ticks = 0;

	public Timers(Bells bells) {
		this.bells = bells;
	}

	public void register(CommandDispatcher<FabricClientCommandSource> dispatcher) {
		dispatcher.register(literal("timer")
				.executes(this::list)
				.then(literal("list").executes(this::list))
				.then(literal("stop").executes(this::stop))
				.then(argument("durée", StringArgumentType.word())
						.executes(ctx -> start(ctx, null))
						.then(argument("message", StringArgumentType.greedyString())
								.executes(ctx -> start(ctx, StringArgumentType.getString(ctx, "message"))))));
	}

	/** Appelé à chaque tick client, hors pause, quand on est dans un monde. */
	public void tick(Minecraft mc) {
		ticks++;
		Iterator<Timer> it = timers.iterator();
		while (it.hasNext()) {
			Timer t = it.next();
			if (ticks >= t.endTick) {
				it.remove();
				String text = "[Minuteur] " + (t.label != null ? t.label : "Minuteur de " + format(t.totalTicks) + " terminé !");
				mc.player.sendSystemMessage(Component.literal(text).withStyle(ChatFormatting.GOLD));
				mc.gui.hud.setOverlayMessage(Component.literal(text).withStyle(ChatFormatting.GOLD), false);
				bells.ring(3, 8, 1.5F);
			}
		}
	}

	public void clear() {
		timers.clear();
	}

	private int start(CommandContext<FabricClientCommandSource> ctx, String label) {
		String raw = StringArgumentType.getString(ctx, "durée");
		long duration = parse(raw);
		if (duration <= 0) {
			ctx.getSource().sendError(Component.literal("Durée invalide : « " + raw + " ». Exemples : 5m, 30s, 1m30s, 1h, ou 5 (minutes)."));
			return 0;
		}
		timers.add(new Timer(ticks + duration, duration, label));
		ctx.getSource().sendFeedback(Component.literal("Minuteur lancé : " + format(duration)
				+ (label != null ? " (" + label + ")" : "")).withStyle(ChatFormatting.GRAY));
		return 1;
	}

	private int list(CommandContext<FabricClientCommandSource> ctx) {
		if (timers.isEmpty()) {
			ctx.getSource().sendFeedback(Component.literal("Aucun minuteur en cours. Usage : /timer 5m [message]").withStyle(ChatFormatting.GRAY));
			return 0;
		}
		for (Timer t : timers) {
			ctx.getSource().sendFeedback(Component.literal("- " + format(t.endTick - ticks) + " restant"
					+ (t.label != null ? " : " + t.label : "")).withStyle(ChatFormatting.GRAY));
		}
		return timers.size();
	}

	private int stop(CommandContext<FabricClientCommandSource> ctx) {
		int n = timers.size();
		timers.clear();
		ctx.getSource().sendFeedback(Component.literal(n + " minuteur(s) annulé(s).").withStyle(ChatFormatting.GRAY));
		return n;
	}

	/** "5m", "30s", "1m30s", "1h", ou un nombre seul = minutes. Renvoie des ticks, ou -1. */
	static long parse(String s) {
		s = s.toLowerCase().trim();
		if (s.matches("\\d+")) {
			return Long.parseLong(s) * 60 * 20;
		}
		Matcher m = DURATION.matcher(s);
		if (s.isEmpty() || !m.matches()) {
			return -1;
		}
		long seconds = 0;
		if (m.group(1) != null) seconds += Long.parseLong(m.group(1)) * 3600;
		if (m.group(2) != null) seconds += Long.parseLong(m.group(2)) * 60;
		if (m.group(3) != null) seconds += Long.parseLong(m.group(3));
		return seconds * 20;
	}

	static String format(long ticks) {
		long total = (ticks + 19) / 20;
		long h = total / 3600, m = (total % 3600) / 60, s = total % 60;
		StringBuilder sb = new StringBuilder();
		if (h > 0) sb.append(h).append("h");
		if (m > 0) sb.append(m).append("m");
		if (s > 0 || sb.isEmpty()) sb.append(s).append("s");
		return sb.toString();
	}
}
