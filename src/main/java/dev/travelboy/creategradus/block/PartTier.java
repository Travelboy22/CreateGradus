package dev.travelboy.creategradus.block;

/** The metal tiers this mod adds parts for. Their limits live in the tier datapack files of the same name. */
public enum PartTier {
	BRONZE("bronze"),
	WROUGHT_IRON("wrought_iron"),
	STEEL("steel"),
	BLACK_STEEL("black_steel");

	private final String id;

	PartTier(String id) {
		this.id = id;
	}

	public String id() {
		return id;
	}
}
