import java.util.Arrays;
import java.util.LinkedList;
import java.util.Queue;

/**
 * Classic micromouse Flood-Fill algorithm.
 *
 * Maintains a distance grid where each cell holds its shortest
 * distance to the nearest goal cell, computed on the known maze.
 * On every step the distances are recalculated (cheap for a 16×16
 * grid) so that newly discovered walls are immediately incorporated.
 * The mouse moves toward the accessible neighbour with the lowest
 * flood value.
 */
public class FloodFill implements Algorithm {

    private int[][] flood;

    @Override
    public String getName() { return "Flood Fill"; }

    @Override
    public void reset() { flood = null; }

    @Override
    public Direction nextMove(Mouse mouse) {
        recalculate(mouse.getKnownMaze());

        int r = mouse.getRow();
        int c = mouse.getCol();
        int minVal = Integer.MAX_VALUE;
        Direction best = null;

        for (Direction d : Direction.values()) {
            if (!mouse.getKnownMaze().hasWall(r, c, d)) {
                int nr = r + d.dRow();
                int nc = c + d.dCol();
                if (Maze.inBounds(nr, nc) && flood[nr][nc] < minVal) {
                    minVal = flood[nr][nc];
                    best = d;
                }
            }
        }
        return best;
    }

    /** BFS from goal cells to compute shortest distances on the known maze. */
    private void recalculate(Maze known) {
        flood = new int[Maze.SIZE][Maze.SIZE];
        for (int[] row : flood) Arrays.fill(row, Integer.MAX_VALUE);

        Queue<int[]> queue = new LinkedList<>();
        for (int[] g : Maze.GOAL_CELLS) {
            flood[g[0]][g[1]] = 0;
            queue.add(new int[]{g[0], g[1]});
        }

        while (!queue.isEmpty()) {
            int[] cell = queue.poll();
            int r = cell[0], c = cell[1];
            int nextDist = flood[r][c] + 1;

            for (Direction d : Direction.values()) {
                if (!known.hasWall(r, c, d)) {
                    int nr = r + d.dRow();
                    int nc = c + d.dCol();
                    if (Maze.inBounds(nr, nc) && flood[nr][nc] > nextDist) {
                        flood[nr][nc] = nextDist;
                        queue.add(new int[]{nr, nc});
                    }
                }
            }
        }
    }
}
