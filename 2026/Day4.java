import java.io.*;
import java.util.*;

public class Day4 {
	/**
	 * Returns whether a sequence of instructions of the given length can
	 * produce the given barcode.
	 */
	public static boolean bashBarcode(String barcode, int instLen) {
		// Imagine chunking the barcode into lengths of instLen.
		// Looking at index 0 of every chunk, there must be at most one non-? character.
		// If there is more than one, it's impossible to produce the barcode.
		// Repeat for all indices.
		for (int offset = 0; offset < instLen; offset++) {
			char guessedChar = '?';
			boolean failed = false;

			for (int i = offset; i < barcode.length(); i += instLen) {
				char c = barcode.charAt(i);
				if (c != '?') {
					if (guessedChar != '?' && guessedChar != c) {
						return false;
					}
					else {
						guessedChar = c;
					}
				}
			}
		}
		return true;
	}

	/** Returns the minimum instruction length to produce the barcode. */
	public static int bashBarcode(String barcode) {
		for (int instLen = 1; instLen < barcode.length(); instLen++) {
			if (bashBarcode(barcode, instLen)) {
				return instLen;
			}
		}
		return barcode.length();
	}

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));
		String longInput = "";
		
		int part1 = 0;
		while (scanner.hasNextLine()) {
			String line = scanner.nextLine();
			part1 += bashBarcode(line);
			longInput += line;
		}

		System.out.println(part1);
		
		int part2 = bashBarcode(longInput);
		System.out.println(part2);
	}
}
