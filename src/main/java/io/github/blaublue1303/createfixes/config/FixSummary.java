package io.github.blaublue1303.createfixes.config;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;

import io.github.blaublue1303.createfixes.mixinplugin.CreateFixesMixinPlugin;

/**
 * One block in the log at server start: which fixes are active, which were switched off in the config,
 * and which switched themselves off because the Create code they need is missing or changed.
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 */
public final class FixSummary {

	private static final Map<String, Boolean> API_RESULT = new LinkedHashMap<>();

	private FixSummary() {}

	/** Records whether a fix that uses Create's API (not a mixin) could be registered. */
	public static synchronized void apiResult(String key, boolean ok) {
		API_RESULT.put(key, ok);
	}

	/** Logs the summary. Call once, after all mixins were checked and all API fixes registered. */
	public static synchronized void log(Logger log) {
		List<String> active = new ArrayList<>();
		List<String> off = new ArrayList<>();
		List<String> disabled = new ArrayList<>();
		List<String> unverified = new ArrayList<>();

		for (FixConfig.Fix fix : FixConfig.fixes()) {
			String key = fix.key();
			String line = "  " + key + " (" + fix.issues() + ")";
			if (!FixConfig.isEnabled(key)) {
				off.add(line + ": switched off in config/createfixes.properties");
				continue;
			}
			Boolean api = API_RESULT.get(key);
			if (api != null) {
				if (api) {
					active.add(line);
				} else {
					disabled.add(line + ": Create API not available in this Create version");
				}
				continue;
			}
			List<String> mixins = CreateFixesMixinPlugin.mixinsOf(key);
			if (!mixins.isEmpty() && mixins.stream().allMatch(CreateFixesMixinPlugin.NOT_IN_CREATE::contains)) {
				disabled.add(line + ": Create code for this fix is not in this Create version");
				continue;
			}
			List<String> changed = mixins.stream().filter(CreateFixesMixinPlugin.INACTIVE::contains).toList();
			if (!changed.isEmpty()) {
				disabled.add(line + ": Create code changed, not applied (" + String.join(", ", changed) + ")");
				continue;
			}
			if (mixins.stream().anyMatch(CreateFixesMixinPlugin.APPLIED_ANY::contains)) {
				boolean checked = mixins.stream().anyMatch(CreateFixesMixinPlugin.VERIFIED::contains);
				active.add(checked ? line : line + ": applied, but the injector check did not run (see log)");
			} else {
				unverified.add(line + ": not applied on this side (client part only)");
			}
		}

		StringBuilder sb = new StringBuilder();
		sb.append("Create Bugfixes status: ").append(active.size()).append(" active, ")
			.append(off.size()).append(" switched off in config, ")
			.append(disabled.size()).append(" disabled because Create changed or lacks the code")
			.append('\n');
		section(sb, "Active", active);
		section(sb, "Switched off in config", off);
		section(sb, "Disabled (Create code changed or missing; the game runs normally)", disabled);
		section(sb, "Client only (not checked here)", unverified);
		sb.append("  Always on, no switch: #10674 Controller Rail in #minecraft:rails (data tag)\n");

		if (disabled.isEmpty()) {
			log.info(sb.toString().stripTrailing());
		} else {
			log.warn(sb.toString().stripTrailing());
		}
	}

	private static void section(StringBuilder sb, String title, List<String> lines) {
		if (lines.isEmpty())
			return;
		sb.append(title).append(":\n");
		for (String l : lines)
			sb.append(l).append('\n');
	}
}
