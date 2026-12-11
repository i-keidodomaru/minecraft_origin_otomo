package io.github.ikeidodomaru.otomo.generated;

import java.util.List;

/** tools/generate.py が data/companions.json から生成する。手で編集しない。 */
public final class GeneratedCompanions {
	private GeneratedCompanions() {
	}

	public record Spec(String id, String model, float width, float height, float modelScale, double speed) {
	}

	public static final double START_DISTANCE = 3.0;
	public static final double STOP_DISTANCE = 2.0;
	public static final double TELEPORT_DISTANCE = 12.0;
	public static final boolean FOLLOW_ACROSS_DIMENSIONS = true;
	public static final boolean WELCOME_ON_FIRST_JOIN = true;
	public static final boolean SUMMON_ITEMS = false;

	public static final List<Spec> ALL = List.of(
		new Spec("jibashan", "cat", 0.6F, 0.9F, 0.7F, 0.3),
		new Spec("hacchi", "bee", 0.55F, 0.85F, 0.65F, 0.28)
	);
}
