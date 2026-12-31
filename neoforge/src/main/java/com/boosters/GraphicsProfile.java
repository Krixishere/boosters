package com.boosters;

/**
 * One-click sets for the cosmetic switches on the Graphics tab. Like {@link BoostersPreset},
 * {@link #CUSTOM} only marks that the switches no longer match a named profile.
 */
public enum GraphicsProfile {
	//      water  lava   fire   portal other  weather sun    stars
	FULL(true, true, true, true, true, true, true, true),
	LIGHT(true, true, true, false, false, true, true, false),
	POTATO(false, false, false, false, false, false, false, false),
	CUSTOM(true, true, true, true, true, true, true, true);

	private final boolean water;
	private final boolean lava;
	private final boolean fire;
	private final boolean portal;
	private final boolean otherBlocks;
	private final boolean weather;
	private final boolean sunAndMoon;
	private final boolean stars;

	GraphicsProfile(boolean water, boolean lava, boolean fire, boolean portal, boolean otherBlocks, boolean weather,
			boolean sunAndMoon, boolean stars) {
		this.water = water;
		this.lava = lava;
		this.fire = fire;
		this.portal = portal;
		this.otherBlocks = otherBlocks;
		this.weather = weather;
		this.sunAndMoon = sunAndMoon;
		this.stars = stars;
	}

	/** No-op for CUSTOM. */
	public void applyTo(BoostersConfig config) {
		if (this == CUSTOM) {
			return;
		}
		config.animateWater = water;
		config.animateLava = lava;
		config.animateFire = fire;
		config.animatePortals = portal;
		config.animateOtherBlocks = otherBlocks;
		config.showWeather = weather;
		config.showSunAndMoon = sunAndMoon;
		config.showStars = stars;
	}

	private boolean matches(BoostersConfig config) {
		return this != CUSTOM
				&& config.animateWater == water
				&& config.animateLava == lava
				&& config.animateFire == fire
				&& config.animatePortals == portal
				&& config.animateOtherBlocks == otherBlocks
				&& config.showWeather == weather
				&& config.showSunAndMoon == sunAndMoon
				&& config.showStars == stars;
	}

	public static GraphicsProfile matching(BoostersConfig config) {
		for (GraphicsProfile profile : values()) {
			if (profile.matches(config)) {
				return profile;
			}
		}
		return CUSTOM;
	}
}
