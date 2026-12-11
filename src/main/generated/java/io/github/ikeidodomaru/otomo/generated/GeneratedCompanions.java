package io.github.ikeidodomaru.otomo.generated;

import java.util.List;

/** tools/generate.py が data/companions.json から生成する。手で編集しない。 */
public final class GeneratedCompanions {
	private GeneratedCompanions() {
	}

	public record Spec(String id, float width, float height, float modelScale, double speed) {
	}

	public static final double START_DISTANCE = 3.0;
	public static final double STOP_DISTANCE = 2.0;
	public static final double TELEPORT_DISTANCE = 12.0;
	public static final boolean FOLLOW_ACROSS_DIMENSIONS = true;

	public static final List<Spec> ALL = List.of(
		new Spec("companion_a", 0.6F, 0.85F, 1.0F, 0.3),
		new Spec("companion_b", 0.5F, 0.6F, 0.75F, 0.32)
	);
}
