/**
 * Contract for every pathfinding algorithm.
 *
 * The simulation loop calls {@link #nextMove(Mouse)} once per step,
 * after the mouse has already scanned the current cell.
 * The implementation must only use {@code mouse.getKnownMaze()}
 * (never the real maze) to honour the fog-of-war constraint.
 */
public interface Algorithm {

    /** Human-readable name of this algorithm. */
    String getName();

    /**
     * Decide the next direction for the mouse to move.
     *
     * @param mouse the virtual mouse (with up-to-date knowledge map)
     * @return direction to move, or {@code null} if stuck
     */
    Direction nextMove(Mouse mouse);

    /** Reset internal state so the algorithm can be reused on a new run. */
    void reset();
}
