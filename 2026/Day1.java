import java.io.*;
import java.util.*;

class Pair implements Comparable<Pair> {
	int id, frequency;

	public Pair(int i, int f) {
		id = i;
		frequency = f;
	}

	// Sort by frequency in ascending order
	public int compareTo(Pair other) {
		return frequency - other.frequency;
	}
}

public class Day1 {
	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));

		// Count the frequency of each id
		int[] frequencies = new int[1000];
		while (scanner.hasNextInt()) {
			int num = scanner.nextInt();
			frequencies[num]++;
		}

		// Make pairs of (id, frequency)
		ArrayList<Pair> list = new ArrayList<>();
		for (int i = 0; i < 1000; i++) {
			if (frequencies[i] > 0) {
				list.add(new Pair(i, frequencies[i]));
			}
		}
		// Sort the list of pairs by frequency (ascending order)
		Collections.sort(list);

		int part1 = 1;
		for (int i = 0; i < 3; i++) {
			part1 *= list.get(list.size() - i - 1).id;
		}
		System.out.println(part1);

		int part2 = 1;
		for (int i = 0; i < 3; i++) {
			part2 *= list.get(i).id;
		}
		System.out.println(part2);
	}
}
