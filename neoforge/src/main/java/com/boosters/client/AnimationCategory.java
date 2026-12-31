package com.boosters.client;

import com.boosters.BoostersConfig;
import net.minecraft.resources.Identifier;

/** Which animation switch an animated texture belongs to. */
public enum AnimationCategory {
	WATER, LAVA, FIRE, PORTAL, OTHER_BLOCK,
	/** Interface, items and everything else that isn't a block: never paused. */
	ALWAYS;

	/** Implemented by SpriteContents.AnimationState, which doesn't know its own texture name. */
	public interface Holder {
		void boosters$setCategory(AnimationCategory category);
	}

	public static AnimationCategory of(Identifier sprite) {
		String path = sprite.getPath();
		if (!path.startsWith("block/")) {
			return ALWAYS;
		}
		if (path.contains("water")) {
			return WATER;
		}
		if (path.contains("lava")) {
			return LAVA;
		}
		if (path.contains("fire")) {
			return FIRE;
		}
		return path.contains("portal") ? PORTAL : OTHER_BLOCK;
	}

	public boolean isPaused() {
		BoostersConfig config = BoostersConfig.get();
		return config.enabled && switch (this) {
			case WATER -> !config.animateWater;
			case LAVA -> !config.animateLava;
			case FIRE -> !config.animateFire;
			case PORTAL -> !config.animatePortals;
			case OTHER_BLOCK -> !config.animateOtherBlocks;
			case ALWAYS -> false;
		};
	}
}
