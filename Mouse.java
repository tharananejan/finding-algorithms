import java.util.ArrayList;
import java.util.List;

/**
 * Virtual micromouse with fog-of-war.
 *
 * The mouse maintains its own knowledge map that starts with only the
 * outer boundary walls.  As it moves through the maze it scans the
 * real maze and updates the knowledge map one cell at a time.
 */
public class Mouse {

    private int row, col;
    private Direction facing;

    /** What the mouse has discovered so far. */
    private final Maze knownMaze;

    /** Cells the mouse has physically occupied. */
    private final boolean[][] visited;

    private int stepCount;
    private int turnCount;
    private final List<int[]> pathHistory;

    // ── constructor ──────────────────────────────────────────────────

    public Mouse() {
        this(Maze.START_ROW, Maze.START_COL, Direction.NORTH);
    }

    public Mouse(int startRow, int startCol, Direction startFacing) {
        this.row    = startRow;
        this.col    = startCol;
        this.facing = startFacing;

        this.knownMaze = new Maze();
        this.knownMaze.initBoundary();          // only outer walls known

        this.visited = new boolean[Maze.SIZE][Maze.SIZE];
        this.stepCount = 0;
        this.turnCount = 0;

        this.pathHistory = new ArrayList<>();
        this.pathHistory.add(new int[]{startRow, startCol});
    }

    // ── sensing ──────────────────────────────────────────────────────

    /**
     * Scan the real maze at the current cell and update knowledge map.
     * Call this BEFORE asking the algorithm for a move.
     */
    public void scan(Maze realMaze) {
        for (Direction d : Direction.values()) {
            if (realMaze.hasWall(row, col, d)) {
                knownMaze.addWall(row, col, d);
            }
            // No wall in real maze → knownMaze already has no wall (default)
        }
        visited[row][col] = true;
    }

    // ── movement ─────────────────────────────────────────────────────

    /**
     * Attempt to move one cell in the given direction.
     *
     * @return {@code true} if the move succeeded
     */
    public boolean move(Direction dir) {
        if (knownMaze.hasWall(row, col, dir)) {
            return false;
        }
        int nr = row + dir.dRow();
        int nc = col + dir.dCol();
        if (!Maze.inBounds(nr, nc)) {
            return false;
        }

        if (dir != facing) {
            turnCount++;
        }

        facing = dir;
        row = nr;
        col = nc;
        stepCount++;
        pathHistory.add(new int[]{nr, nc});
        return true;
    }

    // ── getters ──────────────────────────────────────────────────────

    public int          getRow()         { return row; }
    public int          getCol()         { return col; }
    public Direction    getFacing()      { return facing; }
    public Maze         getKnownMaze()   { return knownMaze; }
    public boolean[][]  getVisited()     { return visited; }
    public int          getStepCount()   { return stepCount; }
    public int          getTurnCount()   { return turnCount; }
    public List<int[]>  getPathHistory() { return pathHistory; }

    /** Number of distinct cells the mouse has occupied. */
    public int getVisitedCount() {
        int count = 0;
        for (boolean[] r : visited) {
            for (boolean v : r) {
                if (v) count++;
            }
        }
        return count;
    }
}
