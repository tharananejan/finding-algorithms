import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * A* search on the known maze.
 *
 * Every call to {@link #nextMove} replans from the mouse's current
 * position to the nearest goal cell using A* with Manhattan-distance
 * heuristic, then returns the direction for the first step.
 * Replanning each step is inexpensive for a 16×16 grid and
 * automatically handles newly discovered walls.
 */
public class AStar implements Algorithm {

    @Override
    public String getName() { return "A*"; }

    @Override
    public void reset() { /* replans every step — nothing to reset */ }

    @Override
    public Direction nextMove(Mouse mouse) {
        List<int[]> path = plan(mouse.getKnownMaze(),
                                mouse.getRow(), mouse.getCol());
        if (path == null || path.isEmpty()) {
            return exploreFallback(mouse);
        }
        int[] next = path.get(0);
        return directionTo(mouse.getRow(), mouse.getCol(), next[0], next[1]);
    }

    // ── A* planner ───────────────────────────────────────────────────

    private List<int[]> plan(Maze known, int sr, int sc) {
        int size = Maze.SIZE;
        int[][] gScore = new int[size][size];
        int[][] cameFromR = new int[size][size];
        int[][] cameFromC = new int[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                gScore[r][c] = Integer.MAX_VALUE;
                cameFromR[r][c] = -1;
                cameFromC[r][c] = -1;
            }
        }
        gScore[sr][sc] = 0;

        // Priority queue entries: {row, col, g, f}
        PriorityQueue<int[]> open = new PriorityQueue<>((a, b) -> a[3] - b[3]);
        open.add(new int[]{sr, sc, 0, heuristic(sr, sc)});

        while (!open.isEmpty()) {
            int[] cur = open.poll();
            int r = cur[0], c = cur[1], g = cur[2];

            if (Maze.isGoal(r, c)) {
                return reconstruct(cameFromR, cameFromC, r, c, sr, sc);
            }

            if (g > gScore[r][c]) continue;   // stale entry

            for (Direction d : Direction.values()) {
                if (!known.hasWall(r, c, d)) {
                    int nr = r + d.dRow(), nc = c + d.dCol();
                    if (Maze.inBounds(nr, nc)) {
                        int ng = g + 1;
                        if (ng < gScore[nr][nc]) {
                            gScore[nr][nc] = ng;
                            cameFromR[nr][nc] = r;
                            cameFromC[nr][nc] = c;
                            open.add(new int[]{nr, nc, ng, ng + heuristic(nr, nc)});
                        }
                    }
                }
            }
        }
        return null;   // no path to goal on known maze
    }

    /** Manhattan distance to the nearest goal cell. */
    private int heuristic(int r, int c) {
        int min = Integer.MAX_VALUE;
        for (int[] g : Maze.GOAL_CELLS) {
            min = Math.min(min, Math.abs(r - g[0]) + Math.abs(c - g[1]));
        }
        return min;
    }

    /** Reconstruct path (excludes the start cell). */
    private List<int[]> reconstruct(int[][] cfR, int[][] cfC,
                                    int gr, int gc, int sr, int sc) {
        List<int[]> path = new ArrayList<>();
        int r = gr, c = gc;
        while (r != sr || c != sc) {
            path.add(new int[]{r, c});
            int pr = cfR[r][c], pc = cfC[r][c];
            r = pr;
            c = pc;
        }
        Collections.reverse(path);
        return path;
    }

    /** Fallback: move toward the nearest accessible unvisited cell. */
    private Direction exploreFallback(Mouse mouse) {
        Maze known = mouse.getKnownMaze();
        int r = mouse.getRow(), c = mouse.getCol();
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow(), nc = c + d.dCol();
                if (Maze.inBounds(nr, nc) && !mouse.getVisited()[nr][nc]) {
                    return d;
                }
            }
        }
        // All neighbours visited — pick any open direction
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow(), nc = c + d.dCol();
                if (Maze.inBounds(nr, nc)) return d;
            }
        }
        return null;
    }

    /** Convert row/col delta to Direction. */
    private Direction directionTo(int r, int c, int nr, int nc) {
        for (Direction d : Direction.values()) {
            if (r + d.dRow() == nr && c + d.dCol() == nc) return d;
        }
        return null;
    }
}
