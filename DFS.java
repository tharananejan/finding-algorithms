import java.util.Stack;

/**
 * Depth-First Search with backtracking.
 *
 * The mouse explores one direction as deeply as possible before
 * backtracking.  It maintains its own visited set and a position stack
 * for backtracking.  When no unvisited accessible neighbour exists,
 * it pops back to the previous cell.
 */
public class DFS implements Algorithm {

    private boolean[][] visited;
    private Stack<int[]> pathStack;

    @Override
    public String getName() { return "DFS"; }

    @Override
    public void reset() {
        visited = null;
        pathStack = null;
    }

    @Override
    public Direction nextMove(Mouse mouse) {
        if (visited == null) {
            visited = new boolean[Maze.SIZE][Maze.SIZE];
            pathStack = new Stack<>();
            pathStack.push(new int[]{mouse.getRow(), mouse.getCol()});
        }

        int r = mouse.getRow();
        int c = mouse.getCol();
        visited[r][c] = true;
        Maze known = mouse.getKnownMaze();

        // Try unvisited accessible neighbours
        for (Direction d : Direction.values()) {
            if (!known.hasWall(r, c, d)) {
                int nr = r + d.dRow();
                int nc = c + d.dCol();
                if (Maze.inBounds(nr, nc) && !visited[nr][nc]) {
                    pathStack.push(new int[]{nr, nc});
                    return d;
                }
            }
        }

        // No unvisited neighbours — backtrack
        if (pathStack.size() > 1) {
            pathStack.pop();   // remove current cell
            int[] prev = pathStack.peek();
            return directionTo(r, c, prev[0], prev[1]);
        }

        return null;   // fully explored — shouldn't happen before reaching goal
    }

    private Direction directionTo(int r, int c, int nr, int nc) {
        for (Direction d : Direction.values()) {
            if (r + d.dRow() == nr && c + d.dCol() == nc) return d;
        }
        return null;
    }
}
