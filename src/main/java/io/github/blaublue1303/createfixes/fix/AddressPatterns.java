package io.github.blaublue1303.createfixes.fix;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

/** Remembers the regular expressions of package addresses, see {@code PackageAddressCacheMixin}. */
public final class AddressPatterns {
	/** More different addresses than this are unusual; the memory is then simply emptied. */
	private static final int LIMIT = 2048;

	private static final Map<String, String> REGEX_OF_ADDRESS = new ConcurrentHashMap<>();
	private static final Map<String, Pattern> COMPILED = new ConcurrentHashMap<>();

	private AddressPatterns() {}

	public static String regexOf(String address, UnaryOperator<String> convert) {
		if (REGEX_OF_ADDRESS.size() >= LIMIT)
			REGEX_OF_ADDRESS.clear();
		return REGEX_OF_ADDRESS.computeIfAbsent(address, convert);
	}

	/** Same result as {@link String#matches}. */
	public static boolean matches(String address, String regex) {
		if (COMPILED.size() >= LIMIT)
			COMPILED.clear();
		return COMPILED.computeIfAbsent(regex, Pattern::compile).matcher(address).matches();
	}
}
