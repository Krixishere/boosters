package com.boosters.util;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Resolves a config list of entity ids ("wither", "somemod:boss") once, so per-entity
 * checks are an identity lookup. Unknown ids are ignored: they usually belong to a mod
 * that isn't installed right now.
 */
public final class EntityTypeFilter {

	private record Resolved(List<String> source, Set<EntityType<?>> types) {
	}

	// Read from both the server and the render thread, so it's swapped as one immutable value.
	private volatile Resolved resolved = new Resolved(List.of(), Set.of());

	/** @param ids replaced (never mutated in place) whenever the config changes */
	public boolean matches(Entity entity, List<String> ids) {
		Resolved current = resolved;
		if (current.source != ids) {
			current = new Resolved(ids, resolve(ids));
			resolved = current;
		}
		return current.types.contains(entity.getType());
	}

	private static Set<EntityType<?>> resolve(List<String> ids) {
		Set<EntityType<?>> types = Collections.newSetFromMap(new IdentityHashMap<>());
		for (String id : ids) {
			Identifier identifier = Identifier.tryParse(id.trim());
			if (identifier != null) {
				BuiltInRegistries.ENTITY_TYPE.getOptional(identifier).ifPresent(types::add);
			}
		}
		return types;
	}
}
