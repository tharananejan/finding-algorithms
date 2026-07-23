import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Dijkstra's shortest-path algorithm on the known maze.
 *
 * Functionally equivalent to BFS on an unweighted grid, but
 * implemented with a priority queue to demonstrate the canonical
 * Dijkstra pattern.  Replans from scratch every step so that
 * newly discovered walls are handled correctly.
 */
public class Dijkstra implements Algorithm {

    @Override
    public String getName() { return "Dijkstra"; }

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

    // ── Dijkstra planner ─────────────────────────────────────────────

    private List<int[]> plan(Maze known, int sr, int sc) {
        int size = Maze.SIZE;
        int[][] dist   = new int[size][size];
        int[][] cfR    = new int[size][size];
        int[][] cfC    = new int[size][size];

        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                dist[r][c] = Integer.MAX_VALUE;
                cfR[r][c]  = -1;
                cfC[r][c]  = -1;
            }
        }
        dist[sr][sc] = 0;

        // {row, col, distance}
        PriorityQueue<int[]> pq = new PriorityQueue<>((a, b) -> a[2] - b[2]);
        pq.add(new int[]{sr, sc, 0});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int r = cur[0], c = cur[1], d = cur[2];

            if (Maze.isGoal(r, c)) {
                return reconstruct(cfR, cfC, r, c, sr, sc);
            }

            if (d > dist[r][c]) continue;

            for (Direction dir : Direction.values()) {
                if (!known.hasWall(r, c, dir)) {
                    int nr = r + dir.dRow(), nc = c + dir.dCol();
                    if (Maze.inBounds(nr, nc)) {
                        int nd = d + 1;
                        if (nd < dist[nr][nc]) {
                            dist[nr][nc] = nd;
                            cfR[nr][nc] = r;
                            cfC[nr][nc] = c;
                            pq.add(new int[]{nr, nc, nd});
                        }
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
