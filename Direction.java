/**
 * Cardinal directions for maze navigation.
 * Ordinal order: NORTH=0, EAST=1, SOUTH=2, WEST=3.
 * Wall bitmask: NORTH=1, EAST=2, SOUTH=4, WEST=8.
 *
 * Row/col convention: row 0 is the TOP of the maze (north edge).
 * NORTH → row-1, SOUTH → row+1, EAST → col+1, WEST → col-1.
 */
public enum Direction {

    NORTH(-1, 0),
    EAST(0, 1),
    SOUTH(1, 0),
    WEST(0, -1);

    private final int dRow;
    private final int dCol;

    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    /** Row delta when moving in this direction. */
    public int dRow() { return dRow; }

    /** Column delta when moving in this direction. */
    public int dCol() { return dCol; }

    /** Bitmask for wall encoding (1 << ordinal). */
    public int bit() { return 1 << ordinal(); }

    /** 90° counter-clockwise turn. */
    public Direction turnLeft() {
        return values()[(ordinal() + 3) % 4];
    }

    /** 90° clockwise turn. */
    public Direction turnRight() {
        return values()[(ordinal() + 1) % 4];
    }

    /** 180° turn. */
    public Direction opposite() {
        return values()[(ordinal() + 2) % 4];
    }
}
