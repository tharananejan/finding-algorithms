import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes run metrics to auto-numbered files in the {@code runs/} directory.
 * Files are named {@code run-1.txt}, {@code run-2.txt}, etc.
 */
public class RunLogger {

    private static final String RUNS_DIR = "runs";

    /**
     * Log a completed run.
     *
     * @param algoName   algorithm display name
     * @param mazeType   how the maze was obtained (e.g. "Random" or filename)
     * @param mouse      the mouse after the run (carries all metrics)
     * @param realMaze   the actual maze (for rendering)
     * @param elapsedMs  wall-clock time in milliseconds
     * @param reachedGoal whether the mouse reached a goal cell
     */
    public static String log(String algoName, String mazeType, Mouse mouse,
                             Maze realMaze, long elapsedMs,
                             boolean reachedGoal) throws IOException {

        Files.createDirectories(Paths.get(RUNS_DIR));

        int runNum = nextRunNumber();
        String filename = RUNS_DIR + File.separator + "run-" + runNum + ".txt";

        double coverage = mouse.getVisitedCount() * 100.0
                          / (Maze.SIZE * Maze.SIZE);

        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            pw.println("========================================");
            pw.println("       MICROMOUSE RUN REPORT");
            pw.println("========================================");
            pw.printf("  Run #        : %d%n", runNum);
            pw.printf("  Date         : %s%n",
                LocalDateTime.now().format(
                    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            pw.printf("  Algorithm    : %s%n", algoName);
            pw.printf("  Maze Type    : %s%n", mazeType);
            pw.printf("  Result       : %s%n",
                reachedGoal ? "GOAL REACHED" : "DID NOT REACH GOAL");
            pw.println("----------------------------------------");
            pw.println("  METRICS");
            pw.println("----------------------------------------");
            pw.printf("  Steps to Goal    : %d%n", mouse.getStepCount());
            pw.printf("  Cells Visited    : %d / %d%n",
                mouse.getVisitedCount(), Maze.SIZE * Maze.SIZE);
            pw.printf("  Exploration      : %.1f%%%n", coverage);
            pw.printf("  Turns Made       : %d%n", mouse.getTurnCount());
            pw.printf("  Execution Time   : %d ms%n", elapsedMs);
            pw.println("========================================");
            pw.println();
            pw.println("=== MAZE (M=mouse, G=goal, S=start, *=path, .=visited) ===");
            pw.println();
            pw.println(realMaze.render(
                mouse.getRow(), mouse.getCol(),
                mouse.getVisited(), mouse.getPathHistory()));
        }

        return filename;
    }

    /** Scan existing files to find the next available run number. */
    private static int nextRunNumber() {
        File dir = new File(RUNS_DIR);
        int max = 0;
        File[] files = dir.listFiles();
        if (files != null) {
            for (File f : files) {
                String name = f.getName();
                if (name.startsWith("run-") && name.endsWith(".txt")) {
                    try {
                        int n = Integer.parseInt(
                            name.substring(4, name.length() - 4));
                        if (n > max) max = n;
                    } catch (NumberFormatException ignored) { }
                }
            }
        }
        return max + 1;
    }
}
