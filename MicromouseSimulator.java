import java.io.File;
import java.io.IOException;
import java.util.Scanner;

/**
 * Terminal-driven micromouse maze simulator.
 *
 * Provides a menu to generate/load mazes, select algorithms,
 * run fog-of-war simulations, and log results to numbered files.
 *
 * Usage:  javac *.java && java MicromouseSimulator
 */
public class MicromouseSimulator {

    private static final Scanner IN = new Scanner(System.in);
    private static final int MAX_STEPS = 10_000;

    private static Maze   currentMaze = null;
    private static String mazeType    = "none";
    private static int    animDelay   = 0;        // ms per step (0 = instant)

    // ── entry point ──────────────────────────────────────────────────

    public static void main(String[] args) {
        printBanner();

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt(">>> ");
            switch (choice) {
                case 1: generateMaze();        break;
                case 2: loadMaze();            break;
                case 3: selectAndRun();        break;
                case 4: showMaze();            break;
                case 5: viewRunHistory();       break;
                case 6: saveMaze();            break;
                case 7: setAnimationSpeed();   break;
                case 0: running = false;       break;
                default: System.out.println("  Invalid choice.\n");
            }
        }
        System.out.println("\nGoodbye!\n");
    }

    // ── banner & menu ────────────────────────────────────────────────

    private static void printBanner() {
        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════╗");
        System.out.println("  ║       MICROMOUSE  MAZE  SIMULATOR        ║");
        System.out.println("  ║         16x16 IEEE Standard Maze         ║");
        System.out.println("  ╚═══════════════════════════════════════════╝");
        System.out.println();
    }

    private static void printMenu() {
        System.out.println("  ┌─────────────────────────────────┐");
        System.out.println("  │          MAIN MENU              │");
        System.out.println("  ├─────────────────────────────────┤");
        System.out.println("  │  1. Generate Random Maze        │");
        System.out.println("  │  2. Load Maze from File         │");
        System.out.println("  │  3. Select Algorithm & Run      │");
        System.out.println("  │  4. Show Current Maze           │");
        System.out.println("  │  5. View Run History            │");
        System.out.println("  │  6. Save Current Maze to File   │");
        System.out.println("  │  7. Set Animation Speed         │");
        System.out.println("  │  0. Exit                        │");
        System.out.println("  └─────────────────────────────────┘");
        String status = currentMaze == null ? "No maze loaded"
                       : "Maze ready (" + mazeType + ")";
        System.out.println("  [Status: " + status + "]");
        System.out.println("  [Animation delay: " + animDelay + " ms]");
        System.out.println();
    }

    // ── 1. Generate random maze ──────────────────────────────────────

    private static void generateMaze() {
        System.out.println("\n  Maze generation options:");
        System.out.println("    1. Perfect maze (no loops — single solution)");
        System.out.println("    2. Maze with loops (multiple paths)");
        int opt = readInt("  Choice [1/2]: ");
        boolean loops = (opt == 2);

        System.out.print("  Enter seed (0 for random): ");
        long seed = readLong();
        if (seed == 0) seed = System.nanoTime();

        currentMaze = MazeGenerator.generate(seed, loops);
        mazeType = loops ? "Random (loops, seed=" + seed + ")"
                         : "Random (perfect, seed=" + seed + ")";

        System.out.println("  Maze generated!  Seed = " + seed);
        System.out.println();
    }

    // ── 2. Load maze from file ───────────────────────────────────────

    private static void loadMaze() {
        System.out.print("  Enter maze file path: ");
        String path = IN.nextLine().trim();
        try {
            currentMaze = MazeFileIO.load(path);
            mazeType = "File: " + path;
            System.out.println("  Maze loaded from " + path);
        } catch (IOException e) {
            System.out.println("  Error loading maze: " + e.getMessage());
        }
        System.out.println();
    }

    // ── 3. Select algorithm & run ────────────────────────────────────

    private static void selectAndRun() {
        if (currentMaze == null) {
            System.out.println("  No maze loaded. Generate or load one first.\n");
            return;
        }

        System.out.println("\n  Select Algorithm:");
        System.out.println("    1. Flood Fill");
        System.out.println("    2. Wall Follower (Left-Hand)");
        System.out.println("    3. Wall Follower (Right-Hand)");
        System.out.println("    4. A*");
        System.out.println("    5. BFS");
        System.out.println("    6. DFS");
        System.out.println("    7. Dijkstra");
        System.out.println("    8. Tremaux");

        int choice = readInt("  Algorithm [1-8]: ");
        Algorithm algo = createAlgorithm(choice);
        if (algo == null) {
            System.out.println("  Invalid algorithm choice.\n");
            return;
        }

        System.out.println("\n  Running " + algo.getName() + " ...\n");
        runSimulation(algo);
    }

    private static Algorithm createAlgorithm(int choice) {
        switch (choice) {
            case 1: return new FloodFill();
            case 2: return new WallFollower(true);
            case 3: return new WallFollower(false);
            case 4: return new AStar();
            case 5: return new BFS();
            case 6: return new DFS();
            case 7: return new Dijkstra();
            case 8: return new Tremaux();
            default: return null;
        }
    }

    // ── simulation loop ──────────────────────────────────────────────

    private static void runSimulation(Algorithm algo) {
        Mouse mouse = new Mouse();
        algo.reset();

        long startTime = System.nanoTime();
        boolean reachedGoal = false;

        while (mouse.getStepCount() < MAX_STEPS) {
            // 1. Scan current cell
            mouse.scan(currentMaze);

            // 2. Check if at goal
            if (Maze.isGoal(mouse.getRow(), mouse.getCol())) {
                reachedGoal = true;
                break;
            }

            // 3. Ask algorithm for next move
            Direction dir = algo.nextMove(mouse);
            if (dir == null) {
                System.out.println("  Algorithm returned null — stuck!");
                break;
            }

            // 4. Move mouse
            boolean moved = mouse.move(dir);
            if (!moved) {
                System.out.println("  Move blocked (wall)! Algorithm error.");
                break;
            }

            // 5. Optional step-by-step animation
            if (animDelay > 0) {
                // ANSI clear screen (works in modern terminals)
                System.out.print("\033[H\033[2J");
                System.out.flush();
                System.out.println("  " + algo.getName()
                    + "  |  Step " + mouse.getStepCount());
                System.out.println(currentMaze.render(
                    mouse.getRow(), mouse.getCol(),
                    mouse.getVisited(), null));
                try { Thread.sleep(animDelay); }
                catch (InterruptedException ignored) { }
            }
        }

        long elapsedMs = (System.nanoTime() - startTime) / 1_000_000;

        // Final scan at goal cell
        mouse.scan(currentMaze);

        // ── print results ────────────────────────────────────────────
        printResults(algo.getName(), mouse, reachedGoal, elapsedMs);

        // ── save to run file ─────────────────────────────────────────
        try {
            String file = RunLogger.log(
                algo.getName(), mazeType, mouse,
                currentMaze, elapsedMs, reachedGoal);
            System.out.println("  Report saved to: " + file);
        } catch (IOException e) {
            System.out.println("  Error saving report: " + e.getMessage());
        }
        System.out.println();
    }

    private static void printResults(String algoName, Mouse mouse,
                                     boolean reachedGoal, long elapsedMs) {
        double coverage = mouse.getVisitedCount() * 100.0
                          / (Maze.SIZE * Maze.SIZE);

        System.out.println();
        System.out.println("  ╔═══════════════════════════════════════════╗");
        System.out.println("  ║            RUN RESULTS                   ║");
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.printf("  ║  Algorithm     : %-24s║%n", algoName);
        System.out.printf("  ║  Result        : %-24s║%n",
            reachedGoal ? "GOAL REACHED" : "DID NOT REACH GOAL");
        System.out.println("  ╠═══════════════════════════════════════════╣");
        System.out.printf("  ║  Steps         : %-24d║%n", mouse.getStepCount());
        System.out.printf("  ║  Cells Visited : %-24d║%n", mouse.getVisitedCount());
        System.out.printf("  ║  Exploration   : %-24s║%n",
            String.format("%.1f%% (%d/%d)", coverage,
                mouse.getVisitedCount(), Maze.SIZE * Maze.SIZE));
        System.out.printf("  ║  Turns Made    : %-24d║%n", mouse.getTurnCount());
        System.out.printf("  ║  Time          : %-24s║%n", elapsedMs + " ms");
        System.out.println("  ╚═══════════════════════════════════════════╝");

        // Show final maze
        System.out.println("\n  Final maze state:");
        System.out.println(currentMaze.render(
            mouse.getRow(), mouse.getCol(),
            mouse.getVisited(), mouse.getPathHistory()));
    }

    // ── 4. Show current maze ─────────────────────────────────────────

    private static void showMaze() {
        if (currentMaze == null) {
            System.out.println("  No maze loaded.\n");
            return;
        }
        System.out.println("\n  Current maze (S=start, G=goal):");
        System.out.println(currentMaze.render(
            -1, -1, null, null));
    }

    // ── 5. View run history ──────────────────────────────────────────

    private static void viewRunHistory() {
        File dir = new File("runs");
        if (!dir.exists() || !dir.isDirectory()) {
            System.out.println("  No runs recorded yet.\n");
            return;
        }
        File[] files = dir.listFiles((d, name) ->
            name.startsWith("run-") && name.endsWith(".txt"));
        if (files == null || files.length == 0) {
            System.out.println("  No runs recorded yet.\n");
            return;
        }

        System.out.println("\n  Saved runs:");
        java.util.Arrays.sort(files);
        for (File f : files) {
            System.out.println("    " + f.getName());
        }

        System.out.print("  Enter run filename to view (or press Enter to skip): ");
        String name = IN.nextLine().trim();
        if (!name.isEmpty()) {
            try {
                String content = new String(
                    java.nio.file.Files.readAllBytes(
                        java.nio.file.Paths.get("runs", name)));
                System.out.println();
                System.out.println(content);
            } catch (IOException e) {
                System.out.println("  Error reading file: " + e.getMessage());
            }
        }
        System.out.println();
    }

    // ── 6. Save maze ─────────────────────────────────────────────────

    private static void saveMaze() {
        if (currentMaze == null) {
            System.out.println("  No maze loaded.\n");
            return;
        }
        System.out.print("  Enter file path to save: ");
        String path = IN.nextLine().trim();
        try {
            MazeFileIO.save(currentMaze, path);
            System.out.println("  Maze saved to " + path);
        } catch (IOException e) {
            System.out.println("  Error saving maze: " + e.getMessage());
        }
        System.out.println();
    }

    // ── 7. Animation speed ───────────────────────────────────────────

    private static void setAnimationSpeed() {
        System.out.println("\n  Animation delay between steps:");
        System.out.println("    0  = Instant (no animation)");
        System.out.println("    50 = Fast");
        System.out.println("    200 = Medium");
        System.out.println("    500 = Slow");
        animDelay = readInt("  Delay (ms): ");
        if (animDelay < 0) animDelay = 0;
        System.out.println("  Animation delay set to " + animDelay + " ms\n");
    }

    // ── helpers ──────────────────────────────────────────────────────

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!IN.hasNextInt()) {
            IN.nextLine();
            System.out.print(prompt);
        }
        int val = IN.nextInt();
        IN.nextLine();   // consume trailing newline
        return val;
    }

    private static long readLong() {
        while (!IN.hasNextLong()) {
            IN.nextLine();
            System.out.print("  Enter a number: ");
        }
        long val = IN.nextLong();
        IN.nextLine();
        return val;
    }
}
