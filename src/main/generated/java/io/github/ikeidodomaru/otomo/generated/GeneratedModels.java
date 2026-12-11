package io.github.ikeidodomaru.otomo.generated;

import java.util.List;
import java.util.Map;

/** tools/generate.py が tools/models.py から生成する。手で編集しない。 */
public final class GeneratedModels {
	private GeneratedModels() {
	}

	public record Cube(int u, int v, float x, float y, float z, float width, float height, float depth, boolean mirror) {
	}

	/** parent が null なら根元の部品。親は必ず子より前に並ぶ。 */
	public record Part(String name, String parent, float pivotX, float pivotY, float pivotZ, List<Cube> cubes) {
	}

	public static final Map<String, List<Part>> MODELS = Map.of(
		"cat", List.of(
			new Part("head", null, 0.0F, 14.0F, 0.0F, List.of(
					new Cube(0, 0, -5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F, false))),
			new Part("right_ear", "head", -3.0F, -8.0F, -0.5F, List.of(
					new Cube(36, 0, -1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F, false))),
			new Part("left_ear", "head", 3.0F, -8.0F, -0.5F, List.of(
					new Cube(36, 0, -1.5F, -3.0F, -0.5F, 3.0F, 3.0F, 1.0F, true))),
			new Part("body", null, 0.0F, 14.0F, 0.0F, List.of(
					new Cube(0, 16, -4.5F, 0.0F, -3.0F, 9.0F, 6.0F, 6.0F, false))),
			new Part("right_arm", null, -5.5F, 14.5F, 0.0F, List.of(
					new Cube(12, 28, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, false))),
			new Part("left_arm", null, 5.5F, 14.5F, 0.0F, List.of(
					new Cube(12, 28, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, true))),
			new Part("right_leg", null, -2.0F, 20.0F, 0.0F, List.of(
					new Cube(0, 28, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, false))),
			new Part("left_leg", null, 2.0F, 20.0F, 0.0F, List.of(
					new Cube(0, 28, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, true))),
			new Part("tail", null, 0.0F, 18.0F, 3.0F, List.of(
					new Cube(44, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, false),
					new Cube(44, 6, -1.0F, -6.0F, 3.0F, 2.0F, 5.0F, 2.0F, false)))),
		"bee", List.of(
			new Part("head", null, 0.0F, 14.0F, 0.0F, List.of(
					new Cube(0, 0, -5.0F, -8.0F, -4.0F, 10.0F, 8.0F, 8.0F, false))),
			new Part("right_antenna", "head", -2.5F, -8.0F, 0.0F, List.of(
					new Cube(36, 0, -0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, false),
					new Cube(40, 0, -1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F, false))),
			new Part("left_antenna", "head", 2.5F, -8.0F, 0.0F, List.of(
					new Cube(36, 0, -0.5F, -3.0F, -0.5F, 1.0F, 3.0F, 1.0F, true),
					new Cube(40, 0, -1.0F, -5.0F, -1.0F, 2.0F, 2.0F, 2.0F, true))),
			new Part("body", null, 0.0F, 14.0F, 0.0F, List.of(
					new Cube(0, 16, -4.5F, 0.0F, -3.0F, 9.0F, 7.0F, 6.0F, false))),
			new Part("right_wing", "body", -1.5F, 1.5F, 3.0F, List.of(
					new Cube(36, 8, -4.0F, -2.0F, 0.0F, 4.0F, 4.0F, 1.0F, false))),
			new Part("left_wing", "body", 1.5F, 1.5F, 3.0F, List.of(
					new Cube(36, 8, 0.0F, -2.0F, 0.0F, 4.0F, 4.0F, 1.0F, true))),
			new Part("tail", "body", 0.0F, 5.5F, 3.0F, List.of(
					new Cube(48, 0, -0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 1.0F, false))),
			new Part("right_arm", null, -5.5F, 15.0F, 0.0F, List.of(
					new Cube(12, 29, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, false))),
			new Part("left_arm", null, 5.5F, 15.0F, 0.0F, List.of(
					new Cube(12, 29, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, true))),
			new Part("right_leg", null, -2.0F, 21.0F, 0.0F, List.of(
					new Cube(0, 29, -1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, false))),
			new Part("left_leg", null, 2.0F, 21.0F, 0.0F, List.of(
					new Cube(0, 29, -1.5F, 0.0F, -1.5F, 3.0F, 3.0F, 3.0F, true))))
	);
}
