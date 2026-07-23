import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Breadth-First Search on the known maze.
 *
 * Every step, BFS plans the shortest path from the mouse's current
 * position to the nearest goal cell (unweighted graph), then returns
 * the first move of that path.  Replanning each step handles wall
 * discoveries automatically.
 */
public class BFS implements Algorithm {

    @Override
    public String getName() { return "BFS"; }

    @Override
    public void reset() { /* replans every step */ }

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

    // ── BFS planner ──────────────────────────────────────────────────

    private List<int[]> plan(Maze known, int sr, int sc) {
        int size = Maze.SIZE;
        int[][] cameFromR = new int[size][size];
        int[][] cameFromC = new int[size][size];
        boolean[][] seen = new boolean[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                cameFromR[r][c] = -1;
                cameFromC[r][c] = -1;
            }
        }

        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{sr, sc});
        seen[sr][sc] = true;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0], c = cur[1];

            if (Maze.isGoal(r, c)) {
                return reconstruct(cameFromR, cameFromC, r, c, sr, sc);
            }

            for (Direction d : Direction.values()) {
                if (!known.hasWall(r, c, d)) {
                    int nr = r + d.dRow(), nc = c + d.dCol();
                    if (Maze.inBounds(nr, nc) && !seen[nr][nc]) {
                        seen[nr][nc] = true;
                        cameFromR[nr][nc] = r;
                        cameFromC[nr][nc] = c;
                        queue.add(new int[]{nr, nc});
                    }
                }
            }
        }
        return null;
    }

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

    private Direction exploreFallback(Mouse mouse) {
        Maze known = mouse.getKnownMaze();
        int r = mouse.getRow(), c = mouse.getCol();
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow(), nc = c + d.dCol();
                if (Maze.inBounds(nr, nc) && !mouse.getVisited()[nr][nc]) return d;
            }
        }
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow(), nc = c + d.dCol();
                if (Maze.inBounds(nr, nc)) return d;
            }
        }
        return null;
    }

    private Direction directionTo(int r, int c, int nr, int nc) {
        for (Direction d : Direction.values()) {
            if (r + d.dRow() == nr && c + d.dCol() == nc) return d;
        }
        return null;
    }
}
