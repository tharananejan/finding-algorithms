import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

/**
 * Generates random solvable 16×16 mazes using the recursive-backtracker
 * algorithm.  Optionally adds extra openings to create loops (more
 * realistic competition-style mazes).
 */
public class MazeGenerator {

    private static final Random RNG = new Random();

    /**
     * Generate a perfect maze (exactly one path between any two cells).
     */
    public static Maze generate() {
        return generate(RNG.nextLong(), false);
    }

    /**
     * Generate a maze with optional loops.
     *
     * @param seed     random seed for reproducibility
     * @param addLoops if {@code true}, remove some walls to create alternative paths
     */
    public static Maze generate(long seed, boolean addLoops) {
        Random rand = new Random(seed);
        Maze maze = new Maze();
        maze.initAllWalls();

        boolean[][] visited = new boolean[Maze.SIZE][Maze.SIZE];
        Stack<int[]> stack = new Stack<>();

        // Start carving from the mouse start position
        int sr = Maze.START_ROW, sc = Maze.START_COL;
        visited[sr][sc] = true;
        stack.push(new int[]{sr, sc});

        while (!stack.isEmpty()) {
            int[] cur = stack.peek();
            int r = cur[0], c = cur[1];

            List<Direction> neighbours = new ArrayList<>();
            for (Direction d : Direction.values()) {
                int nr = r + d.dRow();
                int nc = c + d.dCol();
                if (Maze.inBounds(nr, nc) && !visited[nr][nc]) {
                    neighbours.add(d);
                }
            }

            if (neighbours.isEmpty()) {
                stack.pop();
            } else {
                Direction chosen = neighbours.get(rand.nextInt(neighbours.size()));
                int nr = r + chosen.dRow();
                int nc = c + chosen.dCol();
                maze.removeWall(r, c, chosen);
                visited[nr][nc] = true;
                stack.push(new int[]{nr, nc});
            }
        }

        // Optionally add loops for a more realistic competition maze
        if (addLoops) {
            int loopCount = Maze.SIZE * 2;  // ~32 extra openings
            for (int i = 0; i < loopCount; i++) {
                int r = rand.nextInt(Maze.SIZE);
                int c = rand.nextInt(Maze.SIZE);
                Direction d = Direction.values()[rand.nextInt(4)];
                int nr = r + d.dRow();
                int nc = c + d.dCol();
                if (Maze.inBounds(nr, nc)) {
                    maze.removeWall(r, c, d);
                }
            }
        }

        return maze;
    }
}
