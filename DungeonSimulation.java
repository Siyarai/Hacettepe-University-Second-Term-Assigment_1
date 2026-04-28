import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles loading the dungeon solving it via backtracking,
 * and writing the result to an output file.
 */
public class DungeonSimulation {
    private Room[][] grid;
    private Player player;
    private int startRow, startCol;
    private int endRow, endCol;
    private boolean mapHasKey = false; 
    private int initialHealth;

    private int bestMaxHealth = -1;
    private int bestPathLength = Integer.MAX_VALUE;
    private List<String> bestPathOutput;
    
    /**
     * Reads the dungeon layout and player info from a file.
     * @param filePath path to the input file
     */
    public void loadDungeon(String filePath) {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String[] dimensions = br.readLine().split(" ");
            int rows = Integer.parseInt(dimensions[0]);
            int cols = Integer.parseInt(dimensions[1]);
            grid = new Room[rows][cols];

            int health = Integer.parseInt(br.readLine());
            this.initialHealth = health;
            player = new Player(health);

            String[] startPos = br.readLine().split(" ");
            startRow = Integer.parseInt(startPos[0]);
            startCol = Integer.parseInt(startPos[1]);

            String[] endPos = br.readLine().split(" ");
            endRow = Integer.parseInt(endPos[0]);
            endCol = Integer.parseInt(endPos[1]);

            for (int i = 0; i < rows; i++) {
                // remove spaces between room tokens
                String line = br.readLine().replace(" ", "");
                for (int j = 0; j < cols; j++) {
                    char roomType = line.charAt(j);
                    switch (roomType) {
                        case 'H':grid[i][j] = new HealingRoom();break;
                        case 'T':grid[i][j] = new TrapRoom();break;
                        case 'M':grid[i][j] = new MonsterRoom();break;
                        case 'K':
                            grid[i][j] = new KeyRoom();
                            mapHasKey = true;
                            break;
                        case 'E':grid[i][j] = new EmptyRoom();break;
                        case 'X':grid[i][j] = new ExitRoom();break;


                        case 'A':grid[i][j] = new ArtifactRoom(new ArmorRelic());break;
                        case 'L':grid[i][j] = new ArtifactRoom(new RelicHeal());break;
                        case 'B':grid[i][j] = new ArtifactRoom(new BoostRelic());break;
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    // Starts the backtracking search from the player's starting position.
    public void solveDungeon() {
        List<String> currentPath = new ArrayList<>();
        backtrack(startRow, startCol, currentPath);
        
    }
    /**
     * Recursively explores all paths through the dungeon.
     * Keeps track of the best valid path found so far.
     * @param row current row
     * @param col current column
     * @param currentPath list of steps taken so far
     */
    private void backtrack(int row, int col, List<String> currentPath) {
        // out of bounds check
        if (row < 0 || row >= grid.length || col < 0 || col >= grid[0].length) {
            return;
        }
        // skip already visited rooms to prevent cycles
        if (grid[row][col].isVisited) {
            return;
        }
        // if the room kills the player undo and stop exploring this path
        if (player.getHealth() <= 0) return;
        Room currentRoom = grid[row][col];
        currentRoom.isVisited = true;
        currentRoom.applyEffect(player);
        if (player.getHealth() <= 0) {
            currentRoom.revertEffect(player);
            currentRoom.isVisited = false;
            return;
        }
        String stepInfo = "(" + row + "," + col + "," + player.getHealth() + ")";
        currentPath.add(stepInfo);

        // update best path if this solution is better
        if (currentRoom instanceof ExitRoom && player.hasKey()) {
            if (player.getHealth() > bestMaxHealth || (player.getHealth() == bestMaxHealth && currentPath.size() < bestPathLength)) {
                bestMaxHealth = player.getHealth();
                bestPathLength = currentPath.size();
                bestPathOutput = new ArrayList<>(currentPath);
            }
        }
        // explore in fixed order: Up, Right, Down, Left
        backtrack(row-1, col, currentPath);
        backtrack(row, col+1, currentPath);
        backtrack(row+1, col, currentPath);
        backtrack(row, col-1, currentPath);

        // undo this room's effects before returning to previous step
        currentRoom.revertEffect(player);
        currentRoom.isVisited = false;
        currentPath.remove(currentPath.size()-1);
    }
    /**
     * Writes the result of the dungeon simulation to a file.
     * @param outputFilePath path to the output file
     */
    public void generateOutput(String outputFilePath) {
    try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath))) {
        
        if (bestMaxHealth != -1) {
            writer.write("RESULT: SUCCESS\n");
            writer.write("MAX_HEALTH: " + initialHealth + "\n");
            writer.write("REMAINING_HEALTH: " + bestMaxHealth + "\n");
            writer.write("STEPS: " + (bestPathOutput.size() - 1) + "\n");
            writer.write("PATH:\n");
            
            writer.write(String.join(" -> ", bestPathOutput) + "\n");
            
        } else {
            writer.write("RESULT: FAILURE\n");
            writer.write("MAX_HEALTH: " + initialHealth + "\n");
            
            if (!mapHasKey) {
                writer.write("REASON: No key found.\n");
            } else {
                writer.write("REASON: Player died before reaching the exit.\n");
            }
        }
        
    } catch (IOException e) {
        System.out.println("Error occurred while processing the dungeon file. " + e.getMessage());
    }
}
}