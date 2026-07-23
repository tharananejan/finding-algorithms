import java.util.List;

/**
 * 16×16 maze with per-cell wall bitmasks.
 *
 * Each cell stores an int whose bits encode walls:
 *   bit 0 (1) = NORTH, bit 1 (2) = EAST, bit 2 (4) = SOUTH, bit 3 (8) = WEST.
 *
 * Start position : (15, 0)  — bottom-left corner.
 * Goal cells     : (7,7), (7,8), (8,7), (8,8) — centre of the maze.
 */
public class Maze {

    public static final int SIZE = 16;

    /** The four centre goal cells (IEEE standard). */
    public static final int[][] GOAL_CELLS = {
        {7, 7}, {7, 8}, {8, 7}, {8, 8}
    };

    /** Start position row. */
    public static final int START_ROW = 15;
    /** Start position column. */
    public static final int START_COL = 0;

    private final int[][] walls;

    // ── constructors ─────────────────────────────────────────────────

    public Maze() {
        walls = new int[SIZE][SIZE];
    }

    // ── initialisation ───────────────────────────────────────────────

    /** Set only the outer boundary walls (no internal walls). */
    public void initBoundary() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                walls[r][c] = 0;
            }
        }
        for (int i = 0; i < SIZE; i++) {
            walls[0][i]        |= Direction.NORTH.bit();
            walls[SIZE - 1][i] |= Direction.SOUTH.bit();
            walls[i][0]        |= Direction.WEST.bit();
            walls[i][SIZE - 1] |= Direction.EAST.bit();
        }
    }

    /** Set ALL walls (every cell fully walled — used before carving). */
    public void initAllWalls() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                walls[r][c] = 0xF;   // NORTH | EAST | SOUTH | WEST
            }
        }
    }

    // ── wall operations ──────────────────────────────────────────────

    public boolean hasWall(int row, int col, Direction dir) {
        return (walls[row][col] & dir.bit()) != 0;
    }

    /** Add a wall (and the matching wall on the neighbouring cell). */
    public void addWall(int row, int col, Direction dir) {
        walls[row][col] |= dir.bit();
        int nr = row + dir.dRow();
        int nc = col + dir.dCol();
        if (inBounds(nr, nc)) {
            walls[nr][nc] |= dir.opposite().bit();
        }
    }

    /** Remove a wall (and the matching wall on the neighbouring cell). */
    public void removeWall(int row, int col, Direction dir) {
        walls[row][col] &= ~dir.bit();
        int nr = row + dir.dRow();
        int nc = col + dir.dCol();
        if (inBounds(nr, nc)) {
            walls[nr][nc] &= ~dir.opposite().bit();
        }
    }

    /** Raw bitmask accessor. */
    public int getWalls(int row, int col) { return walls[row][col]; }

    /** Raw bitmask setter (used by MazeFileIO). */
    public void setWalls(int row, int col, int w) { walls[row][col] = w; }

    // ── queries ──────────────────────────────────────────────────────

    public static boolean inBounds(int r, int c) {
        return r >= 0 && r < SIZE && c >= 0 && c < SIZE;
    }

    public static boolean isGoal(int row, int col) {
        for (int[] g : GOAL_CELLS) {
            if (g[0] == row && g[1] == col) return true;
        }
        return false;
    }

    /** Deep copy. */
    public Maze copy() {
        Maze m = new Maze();
        for (int r = 0; r < SIZE; r++) {
            System.arraycopy(this.walls[r], 0, m.walls[r], 0, SIZE);
        }
        return m;
    }

    // ── ASCII rendering ──────────────────────────────────────────────

    /**
     * Render the maze to an ASCII string.
     *
     * @param mouseRow  mouse row (-1 to hide)
     * @param mouseCol  mouse col (-1 to hide)
     * @param visited   visited flags (may be null)
     * @param path      list of [row,col] pairs forming the path (may be null)
     */
    public String render(int mouseRow, int mouseCol,
                         boolean[][] visited, List<int[]> path) {
        StringBuilder sb = new StringBuilder();

        for (int r = 0; r < SIZE; r++) {
            // ── top wall line ────────────────────────────────────────
            for (int c = 0; c < SIZE; c++) {
                sb.append('+');
                sb.append(hasWall(r, c, Direction.NORTH) ? "---" : "   ");
            }
            sb.append("+\n");

            // ── cell content line ────────────────────────────────────
            for (int c = 0; c < SIZE; c++) {
                sb.append(hasWall(r, c, Direction.WEST) ? '|' : ' ');
                sb.append(cellChar(r, c, mouseRow, mouseCol, visited, path));
            }
            sb.append(hasWall(r, SIZE - 1, Direction.EAST) ? '|' : ' ');
            sb.append('\n');
        }

        // ── bottom border ────────────────────────────────────────────
        for (int c = 0; c < SIZE; c++) {
            sb.append('+');
            sb.append(hasWall(SIZE - 1, c, Direction.SOUTH) ? "---" : "   ");
        }
        sb.append("+\n");

        return sb.toString();
    }

    private String cellChar(int r, int c, int mr, int mc,
                            boolean[][] visited, List<int[]> path) {
        if (r == mr && c == mc)         return " M ";
        if (isGoal(r, c))              return " G ";
        if (r == START_ROW && c == START_COL) return " S ";
        if (isOnPath(path, r, c))      return " * ";
        if (visited != null && visited[r][c]) return " . ";
        return "   ";
    }

    private static boolean isOnPath(List<int[]> path, int r, int c) {
        if (path == null) return false;
        for (int[] p : path) {
            if (p[0] == r && p[1] == c) return true;
        }
        return false;
    }
}
