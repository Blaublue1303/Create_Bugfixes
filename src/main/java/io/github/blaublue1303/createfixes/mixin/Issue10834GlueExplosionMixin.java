package io.github.blaublue1303.createfixes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.contraptions.glue.SuperGlueEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

/**
 * Fixes Create issue #10834 (explosions near glued builds lag). For every entity an explosion checks many lines of
 * sight. Glue cannot be hurt, so it can be skipped.
 */
@Mixin(value = SuperGlueEntity.class, remap = false)
public abstract class Issue10834GlueExplosionMixin extends Entity {
	private Issue10834GlueExplosionMixin(EntityType<?> type, Level level) {
		super(type, level);
	}

	@Override
	public boolean ignoreExplosion(Explosion explosion) {
		return true;
	}
}
