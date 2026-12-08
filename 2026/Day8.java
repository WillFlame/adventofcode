public class Day8 {
	public static String password(String seed, int start, int len) {
		StringBuilder pwBuilder = new StringBuilder(seed);
		int n = 1;

		while (pwBuilder.length() < start + len - 1) {
			pwBuilder.append(new StringBuilder(pwBuilder.substring(n - 1, 2*n - 1)).reverse());
			n++;
		}
		return pwBuilder.substring(start - 1, start + len - 1);
	}

	/**
	 * Returns the character at index i (0-indexed).
	 * Observe that the added section grows by triangular numbers, n(n+1)/2, + seed length.
	 * Find the nearest triangular number < i, figure out the offset, then go down a layer.
	 * e.g. For the example,
	 * s[11] = s[6] (n = 3 produces 6, which is 6+5: this is the base)
	 * s[12] = s[5]
	 * s[13] = s[4]
	 * s[14] = s[3]
	 * s[15] is next base
	 * Going down a layer always sets i to 2 * n + offset.
	 * Repeat until i is within seed range.
	 */
	public static char passwordAt(String seed, long i) {
		if (i < seed.length()) {
			return seed.charAt((int)i);
		}
		
		// Compute n in reverse using quadratic formula
		long n = (int)Math.floor((Math.sqrt(1 + 8 * (i - seed.length())) - 1) / 2);
		long base = seed.length() + n * (n + 1)/2;
		long offset = i - base;

		return passwordAt(seed, (2*n - offset));
	}

	public static String password2(String seed, long start, int len) {
		String pw = "";
		for (int i = 0; i < len; i++) {
			long pwIndex = start + i - 1;
			pw += passwordAt(seed, pwIndex);
		}
		return pw;
	}

	public static void main(String[] args) {
		// Part 1
		System.out.println(password("spwrnjck", 1680, 16));
		
		// Part 2
		System.out.println(password2("spwrnjck", 100000000000000L + 1680, 16));
	}
}
