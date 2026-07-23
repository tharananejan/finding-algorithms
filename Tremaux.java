import java.util.ArrayList;
import java.util.List;

/**
 * Trémaux's maze-solving algorithm.
 *
 * Marks passages as they are traversed. Each passage (cell → direction)
 * can be marked 0, 1, or 2 times.  Rules at a junction:
 *   1. Prefer unmarked (mark = 0) passages.
 *   2. If the passage we arrived from was traversed only once, turn back.
 *   3. Otherwise, pick any passage with mark = 1.
 *   4. Never enter a passage with mark ≥ 2.
 *
 * At a dead end, simply turn around.
 */
public class Tremaux implements Algorithm {

    /** marks[row * SIZE + col][direction ordinal] */
    private int[][] marks;
    private Direction lastMoveDir;

    @Override
    public String getName() { return "Trémaux"; }

    @Override
    public void reset() {
        marks = null;
        lastMoveDir = null;
    }

    @Override
    public Direction nextMove(Mouse mouse) {
        if (marks == null) {
            marks = new int[Maze.SIZE * Maze.SIZE][4];
        }

        int r = mouse.getRow();
        int c = mouse.getCol();
        Maze known = mouse.getKnownMaze();

        // Collect accessible directions
        List<Direction> available = new ArrayList<>();
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow(), nc = c + d.dCol();
                if (Maze.inBounds(nr, nc)) {
                    available.add(d);
                }
            }
        }
        if (available.isEmpty()) return null;

        int idx = r * Maze.SIZE + c;
        Direction chosen;

        // Dead end — only one exit
        if (available.size() == 1) {
            chosen = available.get(0);
        } else {
            // Categorise passages
            List<Direction> unmarked     = new ArrayList<>();
            List<Direction> singleMarked = new ArrayList<>();
            for (Direction d : available) {
                int m = marks[idx][d.ordinal()];
                if (m == 0) unmarked.add(d);
                else if (m == 1) singleMarked.add(d);
                // mark ≥ 2 → skip
            }

            if (lastMoveDir != null) {
                Direction cameFrom = lastMoveDir.opposite();
                int cameFromMark = marks[idx][cameFrom.ordinal()];

                if (!unmarked.isEmpty()) {
                    // Prefer an unmarked passage that is NOT back the way we came
                    List<Direction> preferred = new ArrayList<>(unmarked);
                    preferred.remove(cameFrom);
                    chosen = preferred.isEmpty() ? unmarked.get(0) : preferred.get(0);
                } else if (cameFromMark <= 1) {
                    // Turn back if we arrived via a once-traversed passage
                    chosen = cameFrom;
                } else if (!singleMarked.isEmpty()) {
                    chosen = singleMarked.get(0);
                } else {
                    // All passages heavily marked — pick any available
                    chosen = available.get(0);
                }
            } else {
                // First move — pick unmarked or single-marked
                chosen = !unmarked.isEmpty()     ? unmarked.get(0)
                       : !singleMarked.isEmpty() ? singleMarked.get(0)
                       : available.get(0);
            }
        }

        markPassage(r, c, chosen);
        lastMoveDir = chosen;
        return chosen;
    }

    /** Mark both ends of a passage (bidirectional). */
    private void markPassage(int r, int c, Direction d) {
        int idx = r * Maze.SIZE + c;
        marks[idx][d.ordinal()]++;

        int nr = r + d.dRow(), nc = c + d.dCol();
        int nIdx = nr * Maze.SIZE + nc;
        marks[nIdx][d.opposite().ordinal()]++;
    }
}
