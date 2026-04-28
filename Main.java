/**
 * Entry point of the dungeon simulation program.
 * Expects input and output file paths as command-line arguments.
 */
public class Main {
    public static void main(String[] args) {
        if (args.length != 2){
            System.out.println("Invalid number of arguments.");
            System.out.println("Usage: java Main <dungeon_file> <output_file>");
            return;
        }
        String inputFilePath = args[0];
        String outputFilePath = args[1];
        DungeonSimulation simulation = new DungeonSimulation();
        try {
            simulation.loadDungeon(inputFilePath);
            simulation.solveDungeon();
            simulation.generateOutput(outputFilePath);
        } catch (Exception e) {
            System.out.println("Error occurred while processing the dungeon file.");
            e.printStackTrace();
        }

    }
}
