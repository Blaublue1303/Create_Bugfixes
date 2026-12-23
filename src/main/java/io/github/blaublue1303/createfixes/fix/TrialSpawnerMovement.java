package io.github.blaublue1303.createfixes.fix;

import com.simibubi.create.api.contraption.ContraptionMovementSetting;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.world.level.block.Blocks;

/**
 * Trial Spawners follow Create's server setting "movableSpawners" like normal spawners do. Without this,
 * contraptions can carry them away even where the server forbids it. Create's next version has the same rule.
 */
public final class TrialSpawnerMovement {
	private TrialSpawnerMovement() {}

	public static void register() {
		if (ContraptionMovementSetting.REGISTRY.get(Blocks.TRIAL_SPAWNER) == null)
			ContraptionMovementSetting.REGISTRY.register(Blocks.TRIAL_SPAWNER,
				() -> AllConfigs.server().kinetics.spawnerMovement.get());
	}
}
