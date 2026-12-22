import java.io.*;
import java.util.*;

enum Direction {
	UP, DOWN, LEFT, RIGHT
}

class Point {
	int row, col;

	public Point(int row, int col) {
		this.row = row;
		this.col = col;
	}

	public boolean equals(Object other) {
		if (other != null && other instanceof Point p) {
			return row == p.row && col == p.col;
		}
		return false;
	}

	public int hashCode() {
		return row * 100000 + col;
	}

	public String toString() {
		return "(" + row + ", " + col + ")";
	}
}

public class Day9 {
	static char[] allDirs = { '|', '-', 'F', '7', 'J', 'L' };

	public static Set<Direction> charDirs(char c) {
		switch (c) {
			case '|':
				return Set.of(Direction.UP, Direction.DOWN);
			case '-':
				return Set.of(Direction.LEFT, Direction.RIGHT);
			case 'F':
				return Set.of(Direction.DOWN, Direction.RIGHT);
			case '7':
				return Set.of(Direction.DOWN, Direction.LEFT);
			case 'J':
				return Set.of(Direction.UP, Direction.LEFT);
			case 'L':
				return Set.of(Direction.UP, Direction.RIGHT);
		}
		throw new RuntimeException("called charDirs with char " + c);
	}

	public static Point getNeighbour(Point p, Direction dir) {
		switch (dir) {
			case Direction.UP:
				return new Point(p.row - 1, p.col);
			case Direction.DOWN:
				return new Point(p.row + 1, p.col);
			case Direction.LEFT:
				return new Point(p.row, p.col - 1);
			case Direction.RIGHT:
				return new Point(p.row, p.col + 1);
		}
		throw new RuntimeException("impossible");
	}

	public static boolean inBounds(char[][] grid, Point p) {
		return 0 <= p.row && p.row < grid.length &&
			0 <= p.col && p.col < grid[p.row].length;
	}

	public static char gridAt(char[][] grid, Point p) {
		return grid[p.row][p.col];
	}

	/** Returns true if a valid connection exists from p to the direction given. */
	public static boolean validConn(char[][] grid, Point p, Direction dir) {
		Point neighbour = getNeighbour(p, dir);
		if (!inBounds(grid, neighbour)) {
			return false;
		}

		switch (gridAt(grid, neighbour)) {
			case '#':
				return false;
			case '.':
				return true;
			case '|':
				return dir == Direction.UP || dir == Direction.DOWN;
			case '-':
				return dir == Direction.LEFT || dir == Direction.RIGHT;
			case 'F':
				return dir == Direction.LEFT || dir == Direction.UP;
			case '7':
				return dir == Direction.RIGHT || dir == Direction.UP;
			case 'L':
				return dir == Direction.LEFT || dir == Direction.DOWN;
			case 'J':
				return dir == Direction.RIGHT || dir == Direction.DOWN;
			default:
				throw new RuntimeException("illegal character in grid at " + p);
		}
	}

	/** Returns true if the point is 'known': either out of bounds or not '.'. */
	public static boolean isKnown(char[][] grid, Point p) {
		return !inBounds(grid, p) || (gridAt(grid, p) != '.');
	}

	/** Given two directions, returns the trace connecting them. */
	public static char idTrace(Direction dir1, Direction dir2) {
		if (dir2 == Direction.UP || dir2 == Direction.DOWN) {
			if (dir1 == Direction.UP || dir1 == Direction.DOWN) {
				return '|';
			}
			return idTrace(dir2, dir1);
		}

		if (dir1 == Direction.UP) {
			if (dir2 == Direction.DOWN)
				return '|';
			if (dir2 == Direction.LEFT)
				return 'J';
			if (dir2 == Direction.RIGHT)
				return 'L';
		} else if (dir1 == Direction.DOWN) {
			if (dir2 == Direction.LEFT)
				return '7';
			if (dir2 == Direction.RIGHT) {
				return 'F';
			}
		} else {
			return '-';
		}
		throw new RuntimeException("impossible");
	}

	/** Deduces what trace should go at the point, based on surrounding information. */
	public static char deduceTrace(char[][] grid, Point p) {
		ArrayList<Direction> knownAdj = new ArrayList<>();
		ArrayList<Direction> knownConns = new ArrayList<>();

		for (Direction dir: Direction.values()) {
			if (isKnown(grid, getNeighbour(p, dir))) {
				knownAdj.add(dir);

				if (validConn(grid, p, dir)) {
					knownConns.add(dir);
				}
			}
		}

		// 2 adjacent connections, must be connecting these two
		if (knownConns.size() == 2) {
			return idTrace(knownConns.get(0), knownConns.get(1));
		}
		// 2 known adjacent, but both are out of bounds/walls, so must be connecting the other two
		else if (knownAdj.size() == 2 && knownConns.size() == 0) {
			Direction[] dirs = new Direction[2];
			int i = 0;

			for (Direction d: Direction.values()) {
				if (!knownAdj.contains(d)) {
					dirs[i] = d;
					i++;
				}
			}
			return idTrace(dirs[0], dirs[1]);
		}
		// 3 known adjacent with 1 out of bounds/wall, so must be connecting the other two adjacent
		else if (knownAdj.size() == 3 && knownConns.size() == 1) {
			for (Direction d: Direction.values()) {
				if (!knownAdj.contains(d)) {
					return idTrace(knownConns.get(0), d);
				}
			}
			throw new RuntimeException("impossible");
		}
		// Not enough information
		return '.';
	}

	public static boolean deduceTracesOnce(char[][] grid) {
		boolean modified = false;

		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[r].length; c++) {
				Point p = new Point(r, c);
				if (gridAt(grid, p) == '.') {
					char trace = deduceTrace(grid, p);
					if (trace != '.') {
						modified = true;
						grid[r][c] = trace;
					}
				}
			}
		}
		return modified;
	}

	public static void deduceTraces(char[][] grid) {
		boolean modified = true;
		while (modified) {
			modified = deduceTracesOnce(grid);
		}
	}

	public static int tracePrintTime(char trace) {
		switch(trace) {
			case '.':
			case '#':
				return 0;
			case '|':
				return 2;
			case '-':
				return 3;
			case 'F':
				return 5;
			case '7':
				return 7;
			case 'L':
				return 11;
			case 'J':
				return 13;
		}
		throw new RuntimeException("impossible");
	}

	public static int posFactor(int row, int col) {
		return row + 1000 * col + 1;
	}

	public static long gridPrintTime(char[][] grid) {
		long sum = 0;

		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[r].length; c++) {
				sum += posFactor(r, c) * tracePrintTime(grid[r][c]);
			}
		}
		return sum;
	}

	/** When arriving at p from the direction given, returns the next direction to travel in. */
	public static Direction nextDir(char[][] grid, Point p, Direction from) {
		switch (gridAt(grid, p)) {
			case '|':
				return from == Direction.UP ? Direction.UP : Direction.DOWN;
			case '-':
				return from == Direction.LEFT ? Direction.LEFT : Direction.RIGHT;
			case 'F':
				return from == Direction.UP ? Direction.RIGHT : Direction.DOWN;
			case '7':
				return from == Direction.UP ? Direction.LEFT : Direction.DOWN;
			case 'J':
				return from == Direction.DOWN ? Direction.LEFT : Direction.UP;
			case 'L':
				return from == Direction.DOWN ? Direction.RIGHT : Direction.UP;
			default:
				throw new RuntimeException("impossible");
		}
	}

	/** Returns true if no loop exists in the grid. */
	public static boolean hasNoLoop(char[][] grid, int maxLoopLen) {
		// Make sure every point in the grid is not part of a loop
		// Use 'visited' to ensure we only check each point once.
		HashSet<Point> visited = new HashSet<>();
		
		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[r].length; c++) {
				Point p = new Point(r, c);
				if (!visited.contains(p)) {
					boolean noLoop = hasNoLoop(grid, p, visited, maxLoopLen);
					if (!noLoop) {
						return false;
					}
				}
			}
		}
		return true;
	}

	/** Modifies visited. */
	public static boolean hasNoLoop(char[][] grid, Point p, HashSet<Point> visited, int maxLoopLen) {
		// Either this point can't be part of a loop, or travelling on it doesn't produce a loop.

		visited.add(p);
		char ch = gridAt(grid, p);
		Direction dir = Direction.LEFT;

		if (ch == '.' || ch == '#')
			return true;
		
		switch (ch) {
			case '|':
			case 'J':
			case 'L':
				dir = Direction.UP;
				break;
			case '-':
			case 'F':
				dir = Direction.RIGHT;
				break;
			default:
				dir = Direction.DOWN;
		}

		Point curr = getNeighbour(p, dir);

		while (true) {
			visited.add(curr);
			if (curr.equals(p)) {
				// If we're back at the start, this is a "full loop" if we use all the non-# tiles.
				// Otherwise, we found a loop.
				return visited.size() == maxLoopLen;
			}
			
			char c = gridAt(grid, curr);

			if (c == '#') {
				throw new RuntimeException("path led to #!");
			} else if (c == '.') {
				return true;
			} else {
				// Keep travelling otherwise
				dir = nextDir(grid, curr, dir);
				curr = getNeighbour(curr, dir);
			}
		}
	}

	/**
	 * Returns what trace should be at the point, if there is only one option.
	 * If the point is not '.', just returns the trace at that point.
	 */
	public static char guessAt(char[][] grid, Point p, int maxLoopLen) {
		if (gridAt(grid, p) != '.') {
			return gridAt(grid, p);
		}
	
		ArrayList<Direction> knownAdj = new ArrayList<>();
		ArrayList<Direction> knownConns = new ArrayList<>();
		ArrayList<Direction> forcedConns = new ArrayList<>();

		for (Direction dir: Direction.values()) {
			if (isKnown(grid, getNeighbour(p, dir))) {
				knownAdj.add(dir);

				if (validConn(grid, p, dir)) {
					forcedConns.add(dir);
				}
			}

			if (validConn(grid, p, dir)) {
				knownConns.add(dir);
			}
		}
		
		ArrayList<Character> possibleChars = new ArrayList<>();

		for (char c: allDirs) {
			Set<Direction> dirs = charDirs(c);
			boolean possible = true;

			for (Direction d: forcedConns) {
				if (!dirs.contains(d)) {
					possible = false;
					break;
				}
			}

			for (Direction d: dirs) {
				if (!knownConns.contains(d)) {
					possible = false;
					break;
				}
			}

			if (possible) {
				possibleChars.add(c);
			}
		}

		char onlyValid = '.';

		for (char c: possibleChars) {
			char[][] copy = cloneGrid(grid);
			copy[p.row][p.col] = c;
			deduceTraces(copy);

			if (hasNoLoop(copy, maxLoopLen)) {
				if (onlyValid != '.') {
					// There are multiple valid chars, treat as unknown
					return '.';
				}
				onlyValid = c;
			}
		}
		return onlyValid;
	}

	/** Guesses all traces on the grid. If at least one trace was guessed, tries guessing them again. */
	public static boolean guessAll(char[][] grid) {
		int maxLoopLen = validSpaces(grid);
		boolean changed = false;

		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[0].length; c++) {
				Point p = new Point(r, c);
				char ch = guessAt(grid, p, maxLoopLen);

				if (gridAt(grid, p) != ch) {
					grid[r][c] = ch;
					changed = true;
				}
			}
		}

		if (changed) {
			return guessAll(grid);
		}
		return false;
	}

	public static int validSpaces(char[][] grid) {
		int sum = 0;

		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[0].length; c++) {
				if (grid[r][c] != '#') {
					sum++;
				}
			}
		}
		return sum;
	}

	public static char[][] cloneGrid(char[][] grid) {
		char[][] copy = new char[grid.length][grid[0].length];

		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[0].length; c++) {
				copy[r][c] = grid[r][c];
			}
		}
		return copy;
	}

	public static void printGrid(char[][] grid) {
		for (int r = 0; r < grid.length; r++) {
			for (int c = 0; c < grid[r].length; c++) {
				System.out.print(grid[r][c]);
			}
			System.out.println();
		}
	}

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));

		ArrayList<String> input = new ArrayList<>();
        while (scanner.hasNextLine()) {
            input.add(scanner.nextLine());
        }

        char[][] grid = new char[input.size()][input.get(0).length()];

        for (int row = 0; row < input.size(); row++) {
            String line = input.get(row);
			for (int col = 0; col < line.length(); col++) {
				grid[row][col] = line.charAt(col);
			}
        }
		deduceTraces(grid);
		// printGrid(grid);
		System.out.println(gridPrintTime(grid));

		guessAll(grid);
		// printGrid(grid);
		System.out.println(gridPrintTime(grid));
	}
}
