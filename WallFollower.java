/**
 * Wall-follower algorithm (left-hand or right-hand rule).
 *
 * At each step, the mouse tries directions in a priority order
 * relative to its current facing:
 *   Left-hand : LEFT → FORWARD → RIGHT → BACK
 *   Right-hand: RIGHT → FORWARD → LEFT → BACK
 *
 * Works perfectly on simply-connected (perfect) mazes.
 * May loop in mazes with isolated walls or loops.
 */
public class WallFollower implements Algorithm {

    private final boolean leftHand;

    /**
     * @param leftHand {@code true} for left-hand rule, {@code false} for right-hand
     */
    public WallFollower(boolean leftHand) {
        this.leftHand = leftHand;
    }

    @Override
    public String getName() {
        return leftHand ? "Wall Follower (Left-Hand)" : "Wall Follower (Right-Hand)";
    }

    @Override
    public void reset() { /* stateless */ }

    @Override
    public Direction nextMove(Mouse mouse) {
        Direction facing = mouse.getFacing();
        Maze known = mouse.getKnownMaze();
        int r = mouse.getRow();
        int c = mouse.getCol();

        Direction[] priority;
        if (leftHand) {
            priority = new Direction[]{
                facing.turnLeft(), facing, facing.turnRight(), facing.opposite()
            };
        } else {
            priority = new Direction[]{
                facing.turnRight(), facing, facing.turnLeft(), facing.opposite()
            };
        }

        for (Direction d : priority) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow();
                int nc = c + d.dCol();
                if (Maze.inBounds(nr, nc)) {
                    return d;
                }
            }
        }
        return null;   // fully enclosed — should never happen in a valid maze
    }
}
