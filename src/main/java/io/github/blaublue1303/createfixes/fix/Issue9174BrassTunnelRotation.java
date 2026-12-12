package io.github.blaublue1303.createfixes.fix;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.api.contraption.transformable.MovedBlockTransformerRegistries;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.logistics.tunnel.BrassTunnelBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.SidedFilteringBehaviour;

import io.github.blaublue1303.createfixes.CreateFixes;
import net.createmod.catnip.animation.LerpedFloat;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Fixes Create issue #9174 (schematic rotation does not rotate Brass Tunnel filters).
 *
 * <p>Brass Tunnels keep one filter per side, keyed by the absolute direction. When a schematic is
 * rotated or mirrored (or a contraption is placed back down rotated), the block state turns but the
 * filters stay on their old absolute sides, so they end up on the wrong side or disappear.
 *
 * <p>Create offers {@link MovedBlockTransformerRegistries#BLOCK_ENTITY_TRANSFORMERS} for exactly this
 * case, so no mixin is needed: this transformer moves the tunnel's sides, flaps and every side
 * filter (item, amount, "up to") to the rotated direction.
 */
public final class Issue9174BrassTunnelRotation {

	private Issue9174BrassTunnelRotation() {}

	public static void register() {
		MovedBlockTransformerRegistries.BLOCK_ENTITY_TRANSFORMERS
			.register(AllBlockEntityTypes.BRASS_TUNNEL.get(), Issue9174BrassTunnelRotation::transform);
	}

	private static void transform(BlockEntity be, StructureTransform transform) {
		if (!(be instanceof BrassTunnelBlockEntity tunnel))
			return;
		// Tunnels only exist in horizontal orientations; other axes are not handled by Create either.
		if (transform.rotationAxis != null && transform.rotationAxis != Direction.Axis.Y)
			return;
		if (tunnel.getLevel() == null)
			return;
		if (!(tunnel.getBehaviour(FilteringBehaviour.TYPE) instanceof SidedFilteringBehaviour filtering))
			return;

		try {
			HolderLookup.Provider registries = tunnel.getLevel().registryAccess();

			Map<Direction, CompoundTag> filters = new EnumMap<>(Direction.class);
			for (Direction side : Set.copyOf(tunnel.sides)) {
				FilteringBehaviour filter = filtering.get(side);
				if (filter == null)
					continue;
				CompoundTag tag = new CompoundTag();
				filter.write(tag, registries, false);
				filters.put(apply(transform, side), tag);
			}

			Set<Direction> sides = EnumSet.noneOf(Direction.class);
			for (Direction side : tunnel.sides)
				sides.add(apply(transform, side));
			tunnel.sides.clear();
			tunnel.sides.addAll(sides);

			Map<Direction, LerpedFloat> flaps = new EnumMap<>(Direction.class);
			tunnel.flaps.forEach((side, flap) -> flaps.put(apply(transform, side), flap));
			tunnel.flaps.clear();
			tunnel.flaps.putAll(flaps);

			filtering.updateFilterPresence();
			filters.forEach((side, tag) -> {
				FilteringBehaviour filter = filtering.get(side);
				if (filter != null)
					filter.read(tag, registries, false);
			});
		} catch (RuntimeException e) {
			CreateFixes.LOGGER.warn("Could not rotate Brass Tunnel filters at {}", tunnel.getBlockPos(), e);
		}
	}

	private static Direction apply(StructureTransform transform, Direction side) {
		if (side.getAxis().isVertical())
			return side;
		return transform.rotateFacing(transform.mirrorFacing(side));
	}
}
