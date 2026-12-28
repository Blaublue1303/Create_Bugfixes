package io.github.blaublue1303.createfixes.mixinplugin;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import io.github.blaublue1303.createfixes.config.CreateVersion;
import io.github.blaublue1303.createfixes.config.FixConfig;

/**
 * Decides which fix mixins are applied, and makes sure a Create update can never stop the game from starting.
 *
 * <ul>
 *   <li>Fixes switched off in {@code config/createfixes.properties} are not applied at all.</li>
 *   <li>All injections are optional ({@code defaultRequire: 0}). After a mixin was applied this plugin checks
 *   that every injector really found its place in Create's code. If Create changed that code, the fix is
 *   simply inactive and a warning names it, instead of a crash.</li>
 * </ul>
 */
public final class CreateFixesMixinPlugin implements IMixinConfigPlugin {
	private static final Logger LOGGER = LoggerFactory.getLogger("createfixes");
	private static final String PREFIX = "createfixes$";

	/** Create release that contains the fixes already merged on Create's development branch. */
	public static final String NEXT_CREATE = "6.0.11";

	/**
	 * One fix mixin: its config key and the Create versions {@code [since, fixedIn)} that have the bug.
	 * Null means open. Outside of that range the mixin is not applied.
	 */
	private record FixMixin(String key, String since, String fixedIn) {}

	/** Simple mixin class name -> fix. */
	private static final Map<String, FixMixin> FIX_OF_MIXIN = new LinkedHashMap<>();

	private static void fix(String mixin, String key) {
		FIX_OF_MIXIN.put(mixin, new FixMixin(key, null, null));
	}

	private static void untilNext(String mixin, String key, String since) {
		FIX_OF_MIXIN.put(mixin, new FixMixin(key, since, NEXT_CREATE));
	}

	static {
		fix("ThresholdSwitchCapacityMixin", "threshold_switch");
		fix("ThresholdSwitchScreenMixin", "threshold_switch");
		fix("StickyPistonGearboxMixin", "sticky_piston_gearbox");
		fix("PotatoProjectileGravityMixin", "potato_cannon_gravity");
		fix("Issue7743FrogportOwnAddressMixin", "frogport_own_address");
		fix("Issue10890CopycatItemUsedMixin", "copycat_item_used");
		fix("Issue8082RepackagerDupeMixin", "repackager_dupe");
		fix("Issue10486PackagerStockMixin", "gauge_over_request");
		fix("Issue10541MillstoneFullOutputMixin", "millstone_full_output");
		fix("Issue9288FrogportBreakMixin", "frogport_break_drop");
		FIX_OF_MIXIN.put("Issue10747UnpackOverflowMixin", new FixMixin("unpack_overflow", "6.0.2", null));
		fix("Issue10761FanProgressMixin", "fan_progress");
		fix("Issue10587DrillExperienceMixin", "drill_experience");
		fix("Issue10809ToolboxPickMixin", "toolbox_pick_crash");
		fix("Issue9302ChainConnectionMixin", "chain_dupe");
		fix("Issue9799MovedPostboxMixin", "postbox_dupe");
		fix("Issue10247ToolboxExplosionMixin", "toolbox_explosion");
		fix("Issue10408PackagerSaveMixin", "packager_save");
		FIX_OF_MIXIN.put("Issue10054RepeatedItemsMixin", new FixMixin("repeated_items", "6.0.3", null));
		fix("Issue10922GaugeSideClickMixin", "gauge_side_click");
		fix("Issue10292FanDirectionMixin", "fan_direction");
		fix("Issue9381TurtleEggsMixin", "turtle_eggs");
		fix("Issue10459IceWithoutDropsMixin", "ice_without_drops");
		FIX_OF_MIXIN.put("Issue10289DivingHelmetMixin", new FixMixin("diving_helmet_lava", "6.0.7", null));
		fix("Issue10530RadialWrenchMixin", "wrench_menu_check");
		FIX_OF_MIXIN.put("Issue10862InfiniteIngredientsMixin", new FixMixin("endless_ingredients", "6.0.6", null));
		fix("Issue10166ClipboardAddressMixin", "clipboard_addresses");

		untilNext("Issue10426PackagerSimulateMixin", "packager_zero_request", null);
		untilNext("Issue9891BeltFunnelBlockingMixin", "belt_funnel_blocking", null);
		untilNext("Issue10843EmptyListFilterMixin", "empty_filters", "6.0.7");
		untilNext("Issue9294EmptyAttributeFilterMixin", "empty_filters", "6.0.7");
		untilNext("Issue10742TreeFertilizerMixin", "tree_fertilizer_drops", "6.0.9");
		untilNext("Issue10141SmartObserverTankMixin", "smart_observer", null);
		untilNext("Issue10026SmartObserverShulkerMixin", "smart_observer", null);
		untilNext("Issue10351FillStackMixin", "fill_item_stack", null);
		untilNext("Issue10669PloughBreakingMixin", "plough_breaking", null);
		untilNext("Issue10395EjectorBlockMixin", "ejector_position", null);
		untilNext("Issue10395EjectorLaunchMixin", "ejector_position", null);
		untilNext("Issue8007EjectorInputMixin", "ejector_input", null);
		untilNext("Issue8007EjectorSlotLimitMixin", "ejector_input", null);
		untilNext("Issue10151DeskBellTimerMixin", "desk_bell_timer", null);
		untilNext("Issue10471StockKeeperMenuMixin", "stock_keeper_menu", null);
		untilNext("Issue10834GlueExplosionMixin", "glue_explosion_lag", null);
		untilNext("Issue7724BasinRemainderMixin", "basin_remainder", null);
		untilNext("Issue10218ContraptionCollisionMixin", "contraption_collision_crash", "6.0.10");
		untilNext("Issue10721TrainRelocationMixin", "train_relocation_crash", null);
		untilNext("Issue8761ToolboxEqualsMixin", "toolbox_in_vault", "6.0.6");
		untilNext("PackageAddressCacheMixin", "address_match_cache", null);
		untilNext("Issue10696SchematicPasteMixin", "schematic_paste", null);
		untilNext("Issue10209UnboundKeysMixin", "unbound_keys", null);
		untilNext("Issue10165BacktankGlintMixin", "backtank_glint", "6.0.10");
		untilNext("Issue9828TrainHudLayerMixin", "train_hud_layer", "6.0.10");
		untilNext("MaterialChecklistStackMixin", "material_checklist", null);
	}

	/** Mixins whose injections did not all find their target (for the log and the game tests). */
	public static final Set<String> INACTIVE = ConcurrentHashMap.newKeySet();

	/** Mixins left out because this Create version does not have the bug (feature not there yet, or already fixed). */
	public static final Set<String> NOT_IN_CREATE = ConcurrentHashMap.newKeySet();

	/** Mixins whose injections were all found in the finished Create class. */
	public static final Set<String> VERIFIED = ConcurrentHashMap.newKeySet();

	/** Mixins that Mixin applied to a Create class, whether or not the injector check could run. */
	public static final Set<String> APPLIED_ANY = ConcurrentHashMap.newKeySet();

	/** Mixins that should be applied to a class once it is loaded; see {@link #verifyAll}. */
	private static final Set<String> EXPECTED = ConcurrentHashMap.newKeySet();

	/** Config keys that at least one fix mixin implements. */
	public static Set<String> mappedKeys() {
		Set<String> keys = new HashSet<>();
		FIX_OF_MIXIN.values().forEach(f -> keys.add(f.key()));
		return keys;
	}

	/** Simple names of the mixins that implement a config key, sorted. */
	public static List<String> mixinsOf(String key) {
		return FIX_OF_MIXIN.entrySet().stream()
			.filter(e -> e.getValue().key().equals(key))
			.map(Map.Entry::getKey)
			.sorted()
			.toList();
	}

	@Override
	public void onLoad(String mixinPackage) {}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	/** Mixin -> Create class it needs (only there in newer Create versions; older ones do not have the bug). */
	private static final Map<String, String> NEEDS_CLASS = Map.of(
		"Issue8082RepackagerDupeMixin", "com/simibubi/create/content/logistics/stockTicker/PackageOrderWithCrafts.class");

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		String mixin = simpleName(mixinClassName);
		FixMixin fix = FIX_OF_MIXIN.get(mixin);
		String needed = NEEDS_CLASS.get(mixin);
		if (needed != null && CreateFixesMixinPlugin.class.getClassLoader().getResource(needed) == null
			|| fix != null && !CreateVersion.isBetween(fix.since(), fix.fixedIn())) {
			NOT_IN_CREATE.add(mixin);
			LOGGER.debug("Create Bugfixes: {} not needed with Create {}", mixin, CreateVersion.installed());
			return false;
		}
		if (fix != null && !FixConfig.isEnabled(fix.key())) {
			LOGGER.debug("Create Bugfixes: fix '{}' is switched off in the config, {} not applied", fix.key(), mixin);
			return false;
		}
		EXPECTED.add(mixin);
		return true;
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {}

	@Override
	public List<String> getMixins() {
		return null;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {}

	/** One applied mixin, kept until {@link #verifyAll()} has looked at the finished class. */
	private record Applied(String mixin, String target, ClassNode node, Set<String> handlers) {}

	private static final List<Applied> APPLIED = new java.util.ArrayList<>();

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
		APPLIED_ANY.add(simpleName(mixinClassName));
		try {
			Set<String> handlers = new HashSet<>();
			for (MethodNode m : mixinInfo.getClassNode(0).methods)
				if (m.name.startsWith(PREFIX) && isInjector(m))
					handlers.add(m.name);
			if (!handlers.isEmpty()) {
				synchronized (APPLIED) {
					APPLIED.add(new Applied(simpleName(mixinClassName), targetClassName, targetClass, handlers));
				}
			} else {
				// Only adds methods, there is no injection point that could be missing.
				VERIFIED.add(simpleName(mixinClassName));
			}
		} catch (RuntimeException e) {
			LOGGER.warn("Create Bugfixes: could not check {} against {}", mixinClassName, targetClassName, e);
		}
	}

	/**
	 * Checks that every injector found its place in Create's code. MixinExtras injectors (WrapOperation) are
	 * applied after {@link #postApply}, so this runs later, when the target classes are fully transformed.
	 * Target classes that are not loaded yet are loaded (not initialised) first.
	 */
	public static void verifyAll(Iterable<String> targetsToLoad) {
		for (String target : targetsToLoad) {
			try {
				Class.forName(target, false, CreateFixesMixinPlugin.class.getClassLoader());
			} catch (Throwable t) {
				LOGGER.debug("Could not load {}", target, t);
			}
		}
		List<Applied> applied;
		synchronized (APPLIED) {
			applied = List.copyOf(APPLIED);
			APPLIED.clear();
		}
		for (Applied a : applied) {
			Set<String> missing = new HashSet<>(a.handlers());
			for (MethodNode m : a.node().methods) {
				for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
					if (insn instanceof MethodInsnNode call && call.owner.equals(a.node().name))
						missing.removeIf(call.name::endsWith);
				}
			}
			if (!missing.isEmpty()) {
				INACTIVE.add(a.mixin());
				LOGGER.warn("Create Bugfixes: {} did not find its place in {} ({}). This Create version changed that code, "
					+ "the fix is inactive. The game keeps running normally.", a.mixin(), a.target(), missing);
			} else {
				VERIFIED.add(a.mixin());
				LOGGER.debug("Create Bugfixes: {} active", a.mixin());
			}
		}
		for (String mixin : EXPECTED) {
			if (!APPLIED_ANY.contains(mixin) && INACTIVE.add(mixin))
				LOGGER.warn("Create Bugfixes: {} could not be applied to this Create version, the fix is inactive.", mixin);
		}
	}

	private static boolean isInjector(MethodNode m) {
		if (m.visibleAnnotations == null && m.invisibleAnnotations == null)
			return false;
		for (List<AnnotationNode> list : new List[] {m.visibleAnnotations, m.invisibleAnnotations}) {
			if (list == null)
				continue;
			for (AnnotationNode a : list) {
				String d = a.desc;
				if (d.contains("/injection/") || d.contains("/injector/"))
					return true;
			}
		}
		return false;
	}

	private static String simpleName(String className) {
		return className.substring(className.lastIndexOf('.') + 1);
	}
}
