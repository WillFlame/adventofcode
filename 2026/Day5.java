import java.io.*;
import java.util.*;

public class Day5 {
	/**
	 * Returns the set of numbers formed by pressing all the buttons.
	 * Hardcoded since it's too hard to parse the input.
	 */
	public static HashSet<Integer> pressButton(int num) {
		HashSet<Integer> set = new HashSet<>(9);
		String numString = String.valueOf(num);

		set.add(Integer.parseInt(numString.replace('0', '3')));
		set.add(num / 2);
		set.add((num * 10) + 9);
		set.add(num / 10);
		set.add(Integer.parseInt(String.format("%o", num)));
		set.add(num * 5);
		set.add(Integer.parseInt(numString.replace('1', '9')));
		set.add((num * 10) + 4);
		set.add(num * 7);

		return set;
	}

	/**
	 * Returns the set of numbers <= 9999 formed by pressing all the buttons.
	 * Note that it doesn't return the original number if the button did nothing.
	 */
	public static HashSet<Integer> pressButton2(int num) {
		HashSet<Integer> result = new HashSet<>();
		HashSet<Integer> set = pressButton(num);

		for (Integer i: set) {
			if (i <= 9999) {
				result.add(i);
			}
		}
		return result;
	}

	public static int sumSet(HashSet<Integer> set) {
		int sum = 0;

		for (int i: set) {
			sum += i;
		}
		return sum;
	}

	public static void main(String[] args) {
		HashSet<Integer> allNums = new HashSet<Integer>();
		allNums.add(0);

		// For 3 rounds, try pressing all the buttons on all the numbers reached so far.
		for (int i = 0; i < 3; i++) {
			HashSet<Integer> newNums = new HashSet<Integer>(10000);
			for (int j: allNums) {
				HashSet<Integer> genNums = pressButton(j);

				for (int k: genNums) {
					newNums.add(k);
				}
			}
			allNums = newNums;
		}

		System.out.println(sumSet(allNums));

		HashSet<Integer> numsToVisit = new HashSet<Integer>();
		HashSet<Integer> visited = new HashSet<Integer>();
		numsToVisit.add(0);
		visited.add(0);

		// To improve the runtime, only press buttons on numbers we haven't already pressed.
		// Pressing all buttons on a number will give the same result as before.
		while (!numsToVisit.isEmpty()) {
			HashSet<Integer> newNums = new HashSet<>();

			for (int i: numsToVisit) {
				HashSet<Integer> genNums = pressButton2(i);

				for (int j: genNums) {
					if (!visited.contains(j)) {
						newNums.add(j);
						visited.add(j);
					}
				}
			}
			numsToVisit = newNums;
		}

		System.out.println(sumSet(visited));
	}
}
