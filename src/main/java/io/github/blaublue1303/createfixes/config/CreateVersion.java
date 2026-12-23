package io.github.blaublue1303.createfixes.config;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.neoforged.fml.loading.LoadingModList;
import net.neoforged.fml.loading.moddiscovery.ModFileInfo;

/**
 * The installed Create version, readable before any mod class is loaded (the mixin plugin needs it).
 *
 * <p>Mit KI-Unterstuetzung (Claude von Anthropic) erstellt.
 */
public final class CreateVersion {
	private static final Pattern NUMBERS = Pattern.compile("(\\d+)\\.(\\d+)\\.(\\d+)");
	private static String installed;

	private CreateVersion() {}

	/** Version string from Create's mods.toml, or "" if it cannot be read. */
	public static synchronized String installed() {
		if (installed == null) {
			installed = "";
			LoadingModList mods = LoadingModList.get();
			ModFileInfo create = mods == null ? null : mods.getModFileById("create");
			if (create != null)
				installed = create.versionString();
		}
		return installed;
	}

	/**
	 * Whether the installed Create lies in {@code [since, fixedIn)}. Either bound may be null (open).
	 * An unreadable version counts as inside, the injection checks then decide.
	 */
	public static boolean isBetween(String since, String fixedIn) {
		return isBetween(installed(), since, fixedIn);
	}

	static boolean isBetween(String version, String since, String fixedIn) {
		int[] v = parse(version);
		if (v == null)
			return true;
		return (since == null || compare(v, parse(since)) >= 0) && (fixedIn == null || compare(v, parse(fixedIn)) < 0);
	}

	private static int[] parse(String version) {
		Matcher m = NUMBERS.matcher(version);
		if (!m.find())
			return null;
		return new int[] {Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3))};
	}

	private static int compare(int[] a, int[] b) {
		for (int i = 0; i < 3; i++)
			if (a[i] != b[i])
				return Integer.compare(a[i], b[i]);
		return 0;
	}
}
