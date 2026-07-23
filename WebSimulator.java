import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class WebSimulator {

    private static final int PORT = 8080;

    public static void main(String[] args) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/solve", new SolveApiHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Web Simulator started. Navigate to http://localhost:" + PORT);
    }

    // Serves static files from the "ui" directory
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/") || path.equals("")) {
                path = "/index.html";
            }

            File file = new File("ui" + path);
            if (!file.exists() || file.isDirectory()) {
                String response = "404 (Not Found)\n";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            byte[] bytes = Files.readAllBytes(file.toPath());
            
            // Set Content-Type
            if (path.endsWith(".html")) {
                exchange.getResponseHeaders().set("Content-Type", "text/html");
            } else if (path.endsWith(".css")) {
                exchange.getResponseHeaders().set("Content-Type", "text/css");
            } else if (path.endsWith(".js")) {
                exchange.getResponseHeaders().set("Content-Type", "application/javascript");
            }

            exchange.sendResponseHeaders(200, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }

    // Handles algorithm execution
    static class SolveApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(405, -1);
                return;
            }

            // Read request body
            InputStream is = exchange.getRequestBody();
            Scanner scanner = new Scanner(is).useDelimiter("\\A");
            String body = scanner.hasNext() ? scanner.next() : "";

            try {
                // Parse simple JSON: {"algorithm": 4, "maze": [10, 8, ...]}
                int algoStart = body.indexOf("\"algorithm\":") + 12;
                int algoEnd = body.indexOf(",", algoStart);
                if (algoEnd == -1) algoEnd = body.indexOf("}", algoStart);
                int algorithmChoice = Integer.parseInt(body.substring(algoStart, algoEnd).trim());

                int mazeStart = body.indexOf("\"maze\":[") + 8;
                int mazeEnd = body.indexOf("]", mazeStart);
                String mazeArrStr = body.substring(mazeStart, mazeEnd);
                String[] mazeTokens = mazeArrStr.split(",");

                Maze maze = new Maze();
                for (int i = 0; i < 256; i++) {
                    int r = i / 16;
                    int c = i % 16;
                    maze.setWalls(r, c, Integer.parseInt(mazeTokens[i].trim()));
                }

                Algorithm algo = createAlgorithm(algorithmChoice);
                if (algo == null) throw new IllegalArgumentException("Invalid algorithm");

                Mouse mouse = new Mouse();
                algo.reset();

                boolean reachedGoal = false;
                List<Integer> pathPositions = new ArrayList<>();
                List<Integer> visitedPositions = new ArrayList<>();
                
                pathPositions.add(mouse.getRow() * 16 + mouse.getCol()); // Start pos

                int MAX_STEPS = 10000;
                while (mouse.getStepCount() < MAX_STEPS) {
                    mouse.scan(maze);
                    
                    if (Maze.isGoal(mouse.getRow(), mouse.getCol())) {
                        reachedGoal = true;
                        break;
                    }

                    Direction dir = algo.nextMove(mouse);
                    if (dir == null) break;

                    boolean moved = mouse.move(dir);
                    if (!moved) break;
                    
                    pathPositions.add(mouse.getRow() * 16 + mouse.getCol());
                }

                // Collect all visited nodes
                boolean[][] visited = mouse.getVisited();
                for (int r = 0; r < 16; r++) {
                    for (int c = 0; c < 16; c++) {
                        if (visited[r][c]) {
                            visitedPositions.add(r * 16 + c);
                        }
                    }
                }

                // Build JSON response
                StringBuilder jsonResponse = new StringBuilder();
                jsonResponse.append("{");
                jsonResponse.append("\"reachedGoal\": ").append(reachedGoal).append(",");
                jsonResponse.append("\"steps\": ").append(mouse.getStepCount()).append(",");
                
                jsonResponse.append("\"path\": [");
                for (int i = 0; i < pathPositions.size(); i++) {
                    jsonResponse.append(pathPositions.get(i));
                    if (i < pathPositions.size() - 1) jsonResponse.append(",");
                }
                jsonResponse.append("],");
                
                jsonResponse.append("\"visited\": [");
                for (int i = 0; i < visitedPositions.size(); i++) {
                    jsonResponse.append(visitedPositions.get(i));
                    if (i < visitedPositions.size() - 1) jsonResponse.append(",");
                }
                jsonResponse.append("]");
                
                jsonResponse.append("}");

                String response = jsonResponse.toString();
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();

            } catch (Exception e) {
                e.printStackTrace();
                String err = "{\"error\": \"" + e.getMessage() + "\"}";
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(500, err.length());
                OutputStream os = exchange.getResponseBody();
                os.write(err.getBytes());
                os.close();
            }
        }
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
}
