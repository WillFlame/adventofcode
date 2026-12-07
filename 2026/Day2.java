import java.io.*;
import java.util.*;

public class Day2 {
	public static int indexColour(char c) {
		return "roygbv".indexOf(c);
	}

	public static int advanceTo(char curr, char next) {
		int currPos = indexColour(curr);
		int nextPos = indexColour(next);
		int dist = nextPos - currPos + 6;

		if (dist > 6) {
			dist -= 6;
		}
		return dist;
	}

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));
		String input = scanner.nextLine();

		int part1 = 0;
		char last = 'r';

		for (int i = 0; i < input.length(); i++) {
			char curr = input.charAt(i);
			part1 += advanceTo(last, curr);
			last = curr;
		}

		System.out.println(part1);

		HashMap<Character, Integer> freqs = new HashMap<>();

		for (int i = 0; i < input.length(); i++) {
			char curr = input.charAt(i);
			freqs.put(curr, freqs.getOrDefault(curr, 0) + 1);
		}

		// Rearrange the letters in this order to maximize distance
		String ordering = "rvbgyo";
		int part2 = 0;
		char lastLetter = 'r';

		for (int i = 0; i < 6; i++) {
			char curr = ordering.charAt(i);

			if (freqs.get(curr) == null) {
				continue;
			}
			// Travel to the next letter, then repeat that letter as much as possible.
			// Subtract 1 from frequency since travelling to it uses up 1 occurrence.
			part2 += advanceTo(lastLetter, curr) + 6 * (freqs.get(curr) - 1);
			lastLetter = curr;
		}
		System.out.println(part2);
	}
}
