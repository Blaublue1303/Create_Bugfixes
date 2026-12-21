package io.github.blaublue1303.createfixes.mixinplugin;

import java.util.HashSet;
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

	/** Simple mixin class name -> config key. */
	private static final Map<String, String> FIX_OF_MIXIN = Map.of(
		"ThresholdSwitchCapacityMixin", "threshold_switch",
		"ThresholdSwitchScreenMixin", "threshold_switch",
		"StickyPistonGearboxMixin", "sticky_piston_gearbox",
		"PotatoProjectileGravityMixin", "potato_cannon_gravity",
		"Issue7743FrogportOwnAddressMixin", "frogport_own_address",
		"Issue10890CopycatItemUsedMixin", "copycat_item_used",
		"Issue8082RepackagerDupeMixin", "repackager_dupe");

	/** Mixins whose injections did not all find their target (for the log and the game tests). */
	public static final Set<String> INACTIVE = ConcurrentHashMap.newKeySet();

	/** Mixins left out because the Create code they need is not in this Create version. */
	public static final Set<String> NOT_IN_CREATE = ConcurrentHashMap.newKeySet();

	/** Mixins whose injections were all found in the finished Create class. */
	public static final Set<String> VERIFIED = ConcurrentHashMap.newKeySet();

	/** Mixins that Mixin applied to a Create class, whether or not the injector check could run. */
	public static final Set<String> APPLIED_ANY = ConcurrentHashMap.newKeySet();

	/** Config keys that at least one fix mixin implements. */
	public static Set<String> mappedKeys() {
		return Set.copyOf(FIX_OF_MIXIN.values());
	}

	/** Simple names of the mixins that implement a config key, sorted. */
	public static List<String> mixinsOf(String key) {
		return FIX_OF_MIXIN.entrySet().stream()
			.filter(e -> e.getValue().equals(key))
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
		String needed = NEEDS_CLASS.get(simpleName(mixinClassName));
		if (needed != null && CreateFixesMixinPlugin.class.getClassLoader().getResource(needed) == null) {
			NOT_IN_CREATE.add(simpleName(mixinClassName));
			LOGGER.info("Create Bugfixes: {} not needed with this Create version (feature not present)", simpleName(mixinClassName));
			return false;
		}
		String fix = FIX_OF_MIXIN.get(simpleName(mixinClassName));
		if (fix != null && !FixConfig.isEnabled(fix)) {
			LOGGER.debug("Create Bugfixes: fix '{}' is switched off in the config, {} not applied", fix, simpleName(mixinClassName));
			return false;
		}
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
