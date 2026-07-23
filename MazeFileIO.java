import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * Load / save a maze to a plain-text file.
 *
 * File format: 16 lines, each containing 16 space-separated integers.
 * Each integer is the wall bitmask for the corresponding cell
 * (bit 0 = NORTH, bit 1 = EAST, bit 2 = SOUTH, bit 3 = WEST).
 */
public class MazeFileIO {

    /** Save a maze to the given file path. */
    public static void save(Maze maze, String filename) throws IOException {
        try (PrintWriter pw = new PrintWriter(new FileWriter(filename))) {
            for (int r = 0; r < Maze.SIZE; r++) {
                StringBuilder sb = new StringBuilder();
                for (int c = 0; c < Maze.SIZE; c++) {
                    if (c > 0) sb.append(' ');
                    sb.append(maze.getWalls(r, c));
                }
                pw.println(sb.toString());
            }
        }
    }

    /** Load a maze from the given file path. */
    public static Maze load(String filename) throws IOException {
        Maze maze = new Maze();
        try (Scanner sc = new Scanner(new File(filename))) {
            for (int r = 0; r < Maze.SIZE; r++) {
                for (int c = 0; c < Maze.SIZE; c++) {
                    if (!sc.hasNextInt()) {
                        throw new IOException(
                            "Unexpected end of file at row " + r + ", col " + c);
                    }
                    maze.setWalls(r, c, sc.nextInt());
                }
            }
        }
        return maze;
    }
}
