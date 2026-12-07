import java.io.*;
import java.util.*;

public class Day6 {
	/** The adjacency list of all nodes. */
	static HashMap<Integer, HashSet<Integer>> adj = new HashMap<>();

	/** Returns whether a node is on the edge, given a set of nodes already 'removed'. */
	public static boolean isEdge(int node, HashSet<Integer> visited) {
		HashSet<Integer> connected = adj.get(node);

		int notEdgeConn = 0;
		for (int conn: connected) {
			if (!visited.contains(conn)) {
				notEdgeConn++;
			}
		}
		return notEdgeConn < 4;
	}

	/**
	 * Returns the centre of the grid by repeatedly peeling away all the edge nodes.
	 * @param rem The remaining nodes that are still part of the grid
	 * @param visited The nodes that have been peeled off.
	 * @return The id of the final remaining node in the centre.
	 */
	public static int findCentre(Set<Integer> rem, HashSet<Integer> visited) {
		if (rem.isEmpty()) {
			throw new RuntimeException("failed to find centre");
		}

		if (rem.size() == 1) {
			return rem.iterator().next();
		}

		HashSet<Integer> centres = new HashSet<>();
		HashSet<Integer> newVisited = new HashSet<Integer>(visited);

		for (int n: rem) {
			if (isEdge(n, visited)) {
				newVisited.add(n);
			} else {
				centres.add(n);
			}
		}

		return findCentre(centres, newVisited);
	}

	/** Returns the next node along the edge, from the current node. */
	public static int walkEdge(int curr, HashSet<Integer> visited) {
		for (int c: adj.get(curr)) {
			if (!visited.contains(c) && adj.get(c).size() <= 3) {
				return c;
			}
		}
		throw new RuntimeException("couldn't walk on edge from " + curr + " " + visited);
	}

	/** Builds an arbitrary edge of the square from the grid. */
	public static ArrayList<Integer> buildEdge() {
		int corner = -1;

		// Find any corner: it'll only have 2 neighbours.
		for (int n: adj.keySet()) {
			if (adj.get(n).size() == 2) {
				corner = n;
				break;
			}
		}

		int curr = corner;
		ArrayList<Integer> edge = new ArrayList<>();
		edge.add(corner);
		HashSet<Integer> visited = new HashSet<>();
		visited.add(corner);

		while (adj.get(curr).size() != 2 || curr == corner) {
			int newEdgeNode = walkEdge(curr, visited);
			edge.add(newEdgeNode);
			visited.add(newEdgeNode);
			curr = newEdgeNode;
		}
		return edge;
	}

	/** Returns the node on the next row that's in the same column as 'node'. */
	public static int walkFrontier(int node, HashSet<Integer> visited) {
		for (int c: adj.get(node)) {
			if (!visited.contains(c)) {
				return c;
			}
		}
		throw new RuntimeException("failed to walk on frontier from " + node);
	}

	/**
	 * Builds a grid from the adjacency list, starting from an edge.
	 * Then builds line by line from the edge.
	 */
	public static ArrayList<ArrayList<Integer>> buildGrid() {
		ArrayList<Integer> edge = buildEdge();
		ArrayList<ArrayList<Integer>> grid = new ArrayList<>();
		grid.add(edge);

		ArrayList<Integer> currEdge = edge;
		HashSet<Integer> visited = new HashSet<>();
		for (int n: edge) {
			visited.add(n);
		}

		for (int i = 0; i < edge.size() - 1; i++) {
			ArrayList<Integer> newEdge = new ArrayList<>();
			for (int c: currEdge) {
				int n = walkFrontier(c, visited);
				newEdge.add(n);
				visited.add(n);
			}
			grid.add(newEdge);
			currEdge = newEdge;
		}
		return grid;
	}

	public static void printGrid(ArrayList<ArrayList<Integer>> grid) {
		for (ArrayList<Integer> line: grid) {
			for (int i = 0; i < line.size(); i++) {
				System.out.print(line.get(i));

				if (i != line.size() - 1) {
					System.out.print("\t");
				}
			}
			System.out.println();
		}
	}

	public static void main(String[] args) throws IOException {
		Scanner scanner = new Scanner(new File("input.txt"));

		while (scanner.hasNextLine()) {
			String line = scanner.nextLine();
			String[] parts = line.split("-");
			int node = Integer.parseInt(parts[0]);

			for (String s: parts[1].split(",")) {
				int c = Integer.parseInt(s);
				adj.putIfAbsent(node, new HashSet<Integer>());
				adj.putIfAbsent(c, new HashSet<Integer>());

				// Add the connection in both directions
				adj.get(node).add(c);
				adj.get(c).add(node);
			}
		}

		// Part 1
		System.out.println(findCentre(adj.keySet(), new HashSet<Integer>()));

		// For part 2, use this to get a grid that's easy to paste into a spreadsheet.
		// Then manually calculate the transforms required for the answer.
		printGrid(buildGrid());
	}
}
