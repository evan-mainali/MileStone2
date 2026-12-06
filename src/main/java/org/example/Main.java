package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        MapLoader loader = new MapLoader("map/layout.txt", "map/content.txt");
        GameMap gameMap;

        try {
            gameMap = loader.load();
        } catch (Exception e) {
            System.err.println("Failed to load map files: " + e.getMessage());
            return;
        }

        List<String> allItems = List.of("keycard", "passcode", "flashlight");

        EndCondition win = new WinCondition(
                allItems,
                1,
                "You collected all items and stabilized oxygen above 10! YOU WIN!"
        );

        EndCondition lose = new LoseCondition(
                "Escape-Pod",
                win,
                "You failed to secure all items and sufficient oxygen in time. GAME OVER."
        );

        gameMap.addEndCondition(win);
        gameMap.addEndCondition(lose);

        Scanner scanner = new Scanner(System.in);
        Parser parser = new Parser();

        System.out.println("Whats your name");
        String playerName = scanner.nextLine();

        Player player = new Player(playerName);
        gameMap.setPlayer(player);

        System.out.println("=== Welcome to the Simulation Adventure Game " + playerName + " ===");
        System.out.println("You are currently in R0: Starting area");

        // 1. Create a flag to track if the user typed exit
        boolean exitedExplicitly = false;

        while (gameMap.isRunning()) {
            System.out.print("\n> ");
            String input = scanner.nextLine();

            // 2. Check if the user's input is "exit" (case-insensitive)
            if (input.trim().equalsIgnoreCase("exit")) {
                exitedExplicitly = true;
            }

            String response = parser.parse(gameMap, input);
            System.out.println(response);
        }


        if (exitedExplicitly) {
            for (EndCondition condition : gameMap.getEndConditions()) {
                if (condition.isMet(gameMap)) {
                    System.out.println(condition.getMessage());
                    break;
                }
            }
        }

        scanner.close();
        System.out.println("Thanks for playing!");
    }
}