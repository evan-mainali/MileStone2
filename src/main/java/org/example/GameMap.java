package org.example;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GameMap {
    private Room currentRoom;
    private boolean running;
    private Map<String, Integer> resources;
    private List<Machine> machines;
    private List<EndCondition> endConditions;
    private int tickCount;
    private Player player = new Player("Player");
    private boolean flashlightOn = false;
    private Score score = new Score();

    public GameMap(Room startingRoom) {
        this.currentRoom = startingRoom;
        this.running = true;
        this.resources = new HashMap<>();
        this.machines = new ArrayList<>();
        this.endConditions = new ArrayList<>();
        this.tickCount = 0;
    }

    public boolean isRunning() { return running; }
    public void setRunning(boolean running) { this.running = running; }
    public Room getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(Room currentRoom) { this.currentRoom = currentRoom; }

    public void addEndCondition(EndCondition endCondition) { endConditions.add(endCondition); }
    public void addMachine(Machine machine) { machines.add(machine); }
    public List<Machine> getMachines() { return machines; }

    public void setResource(String name, int amount) { resources.put(name, amount); }
    public int getResource(String name) { return resources.getOrDefault(name, 0); }
    public Map<String, Integer> getResources() { return resources; }
    public int getTickCount() { return tickCount; }

    public String tick() {
        tickCount++;
        StringBuilder sb = new StringBuilder();

        List<Machine> producers = new ArrayList<>();
        List<Machine> converters = new ArrayList<>();
        List<Machine> consumers = new ArrayList<>();

        for (Machine m : machines) {
            if (!m.isOn()) continue;
            if (m instanceof Producer && m instanceof Consumer) {
                converters.add(m);
            } else if (m instanceof Producer) {
                producers.add(m);
            } else if (m instanceof Consumer) {
                consumers.add(m);
            }
        }

        for (Machine m : producers) {
            String res = ((Producer) m).getProducedResource();
            int amt = ((Producer) m).getProducedAmount();
            resources.put(res, getResource(res) + amt);
            sb.append(m.tick()).append("\n");
        }

        for (Machine m : converters) {
            Consumer c = (Consumer) m;
            Producer p = (Producer) m;
            String usedRes = c.getConsumedResource();
            int usedAmt = c.getConsumedAmount();

            if (getResource(usedRes) >= usedAmt) {
                resources.put(usedRes, getResource(usedRes) - usedAmt);
                resources.put(p.getProducedResource(), getResource(p.getProducedResource()) + p.getProducedAmount());
                sb.append(m.tick()).append("\n");
            }
        }

        for (Machine m : consumers) {
            Consumer c = (Consumer) m;
            String usedRes = c.getConsumedResource();
            int usedAmt = c.getConsumedAmount();

            if (getResource(usedRes) >= usedAmt) {
                resources.put(usedRes, getResource(usedRes) - usedAmt);
                sb.append(m.tick()).append("\n");
            } else {
                sb.append(m.getName()).append(" lacks ").append(usedRes).append(".\n");
            }
        }

        // REMOVED the automatic endCondition check here so the game
        // doesn't stop or print messages mid-game!

        return sb.toString().trim();
    }

    // Fixed method name casing: setPlayer instead of setPLayer
    public void setPlayer(Player player) {
        this.player = player;
    }

    public String getInventory() {
        return player.displayInventory();
    }

    public String takeItem(String itemName) {
        Item target = null;
        for (Item i : currentRoom.getItems()) {
            if (i.getName().equalsIgnoreCase(itemName)) {
                target = i;
                break;
            }
        }

        if (target != null) {
            player.addItem(target);
            currentRoom.removeItem(target);
            return "You took "+target.getName();
        } else {
            return "No such item in this room";
        }
    }

    // Add this getter so Parser can read the conditions on exit
    public List<EndCondition> getEndConditions() {
        return endConditions;
    }

    public Player getPlayer(){
        return player;
    }

    public boolean isFlashlightOn() {
        return flashlightOn;
    }

    public void setFlashlightOn(boolean flashlightOn) {
        this.flashlightOn = flashlightOn;
    }

    public Score getScore(){
        return score;
    }
}

