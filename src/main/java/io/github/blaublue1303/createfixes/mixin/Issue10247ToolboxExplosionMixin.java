package io.github.blaublue1303.createfixes.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;

import com.simibubi.create.content.equipment.toolbox.ToolboxBlock;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;

/**
 * Fixes Create issue #10247 (explosions delete Toolboxes with everything in them). Like most blocks, a Toolbox only had a
 * chance to drop when it was blown up. Now it always drops, like a Shulker Box.
 */
@Mixin(value = ToolboxBlock.class, remap = false)
public abstract class Issue10247ToolboxExplosionMixin extends HorizontalDirectionalBlock {
	private Issue10247ToolboxExplosionMixin(Properties properties) {
		super(properties);
	}

	@Override
	protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
		return super.getDrops(state, params.withOptionalParameter(LootContextParams.EXPLOSION_RADIUS, null));
	}
}
