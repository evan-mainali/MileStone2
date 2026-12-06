package org.example;

import java.util.List;

public class WinCondition implements EndCondition {
    private List<String> requiredItems;
    private int minOxygen;
    private String message;

    public WinCondition(List<String> requiredItems, int minOxygen, String message) {
        this.requiredItems = requiredItems;
        this.minOxygen = minOxygen;
        this.message = message;
    }

    @Override
    public boolean isMet(GameMap map) {
        // 1. Check if oxygen is strictly more than 10
        int currentOxygen = map.getResources().getOrDefault("oxygen", 0);
        if (currentOxygen <= minOxygen) {
            return false;
        }

        // 2. Check if player holds all required items
        List<Item> inventory = map.getPlayer().getInventoryItems();
        for (String reqName : requiredItems) {
            boolean hasItem = false;
            for (Item item : inventory) {
                if (item.getName().equalsIgnoreCase(reqName)) {
                    hasItem = true;
                    break;
                }
            }
            if (!hasItem) {
                return false;
            }
        }

        return true;
    }

    @Override
    public String getMessage() {
        return message;
    }
}