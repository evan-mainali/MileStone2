package org.example;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.List;

public class Player {
    private List<Item> inventory;
    private String name;

    public Player(String name) {
        this.inventory = new ArrayList<>();
        this.name = name;
    }

    public void addItem(Item item) {
        inventory.add(item);
    }

    public void removeItem(Item item) {
        inventory.remove(item);
    }

    public List<Item> getInventory() {
        return inventory;
    }


    public String displayInventory() {
        if (inventory.isEmpty()) {
            return "Your inventory is empty.";
        }

        String result = "Inventory:\n";
        for (Item item : inventory) {
            result += "- " + item.getName() + ": " + item.getDescription() + "\n";
        }
        return result.trim();
    }

    public String getName(){
        return name;
    }

    public List<Item> getInventoryItems(){
        return inventory;
    }
}

