package org.example;

public class LoseCondition implements EndCondition {
    private String exitRoomName;
    private EndCondition winCondition;
    private String message;

    public LoseCondition(String exitRoomName, EndCondition winCondition, String message) {
        this.exitRoomName = exitRoomName;
        this.winCondition = winCondition;
        this.message = message;
    }

    @Override
    public boolean isMet(GameMap map) {
        // Never trigger a loss if the player just won
        if (winCondition.isMet(map)) {
            return false;
        }

        // Lose 1: Oxygen hits 0 or below
        int currentOxygen = map.getResources().getOrDefault("oxygen", 9);
        if (currentOxygen <= 0) {
            return true;
        }

        // Lose 2: Player entered the Escape-Pod without meeting the win requirements
        if (map.getCurrentRoom().getName().equalsIgnoreCase(exitRoomName)) {
            return true;
        }

        return false;
    }

    @Override
    public String getMessage() {
        return message;
    }
}