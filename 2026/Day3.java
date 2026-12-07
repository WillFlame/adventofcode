import java.io.*;
import java.util.*;

class Point {
	int x, y;

	public Point(int x, int y) {
		this.x = x;
		this.y = y;
	}

	public boolean equals(Object other) {
		if (other instanceof Point p) {
			return x == p.x && y == p.y;
		}
		return false;
	}

	public int hashCode() {
		return x * 100000 + y;
	}

	public String toString() {
		return "Point(" + x + ", " + y + ")";
	}
}

public class Day3 {
	public static int countSquares(ArrayList<Point> points, HashSet<Point> pointSet) {
		int sum = 0;

		for (int i = 0; i < points.size(); i++) {
			Point p1 = points.get(i);

			// Try all possible pairs, using the 2nd point as the diagonal point.
			for (int j = i + 1; j < points.size(); j++) {
				Point p2 = points.get(j);
				Point p3 = new Point(p1.x, p2.y);
				Point p4 = new Point(p2.x, p1.y);

				boolean validSquare =
					p1.x != p2.x && p1.y != p2.y &&
					pointSet.contains(p3) &&
					pointSet.contains(p4) &&
					// Only allow valid if p2 is below-right of p1, not below-left
					(p2.x - p1.x) == (p2.y - p1.y);

				if (validSquare) {
					sum++;
				}
			}
		}
		return sum;
	}

	/**
	 * Treating the two points as forming one side of the square,
	 * checks whether the other two points are also trees.
	 */
	public static boolean attemptSquare(HashSet<Point> pointSet, Point p1, Point p2) {
		int dx = p2.x - p1.x;
		int dy = p2.y - p1.y;
		Point p3 = new Point(p2.x + dy, p2.y - dx);
		Point p4 = new Point(p3.x - dx, p3.y - dy);

		return pointSet.contains(p3) && pointSet.contains(p4);
	}

	public static int countSquares2(ArrayList<Point> points, HashSet<Point> pointSet) {
		int sum = 0;

		for (int i = 0; i < points.size(); i++) {
			Point p1 = points.get(i);

			for (int j = i + 1; j < points.size(); j++) {
				Point p2 = points.get(j);

				if (attemptSquare(pointSet, p1, p2)) {
					sum++;
				}
			}
		}
		// All squares end up getting double-counted
		return sum / 2;
	}

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));

		int y = 0;
		ArrayList<Point> points = new ArrayList<>();
		HashSet<Point> pointSet = new HashSet<>();

		while (scanner.hasNextLine()) {
			String line = scanner.nextLine();

			for (int x = 0; x < line.length(); x++) {
				if (line.charAt(x) == '#') {
					Point p = new Point(x, y);
					points.add(p);
					pointSet.add(p);
				}
			}
			y++;
		}

		System.out.println(countSquares(points, pointSet));
		System.out.println(countSquares2(points, pointSet));
	}
}
