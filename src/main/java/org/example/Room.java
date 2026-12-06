package org.example;

import java.util.ArrayList;
import java.util.List;

public class Room extends GameObject {
    private List<Exit> exits;
    private List<Item> items;
    private List<Npc> npcs;
    private List<Machine> machines;

    public Room(String name, String description) {
        super(name, description);
        this.exits = new ArrayList<>();
        this.items = new ArrayList<>();
        this.npcs = new ArrayList<>();
        this.machines = new ArrayList<>();
    }

    public void addExit(Exit exit) {
        exits.add(exit);
    }

    public List<Exit> getExits() {
        return exits;
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public List<Item> getItems() {
        return items;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public void addNpc(Npc npc) {
        npcs.add(npc);
    }

    public List<Npc> getNpcs() {
        return npcs;
    }

    public void addMachine(Machine machine) {
        machines.add(machine);
    }

    public List<Machine> getMachines() {
        return machines;
    }

    public Machine getMachine(String name) {
        for (Machine m : machines) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();

        // Room Name and Description
        sb.append("Room: ").append(getName()).append("\n");
        sb.append(getDescription()).append("\n");

        // Exits
        sb.append("Exits: ");
        if (exits.isEmpty()) {
            sb.append("None");
        } else {
            for (int i = 0; i < exits.size(); i++) {
                sb.append(exits.get(i).getName());
                if (i < exits.size() - 1) {
                    sb.append(", ");
                }
            }
        }
        sb.append("\n");

        // Items
        if (!items.isEmpty()) {
            sb.append("Items: ");
            for (int i = 0; i < items.size(); i++) {
                sb.append(items.get(i).getName());
                if (i < items.size() - 1) {
                    sb.append(", ");
                }
            }
            sb.append("\n");
        }

        // Machines (Milestone Two requirement)
        if (!machines.isEmpty()) {
            sb.append("Machines: ");
            for (int i = 0; i < machines.size(); i++) {
                Machine m = machines.get(i);
                String state = m.isOn() ? "ON" : "OFF";
                sb.append(m.getName()).append(" (").append(state).append(")");
                if (i < machines.size() - 1) {
                    sb.append(", ");
                }
            }
            sb.append("\n");
        }

        // NPCs
        if (!npcs.isEmpty()) {
            sb.append("People: ");
            for (int i = 0; i < npcs.size(); i++) {
                sb.append(npcs.get(i).getName());
                if (i < npcs.size() - 1) {
                    sb.append(", ");
                }
            }
            sb.append("\n");
        }

        return sb.toString().trim();
    }
}