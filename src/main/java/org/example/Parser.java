package org.example;

import java.util.Map;

public class Parser {

    public Parser() {}

    public String parse(GameMap map, String input) {
        if (input == null || input.trim().isEmpty()) {
            return "Please enter a command.";
        }

        String[] parts = input.trim().split("\\s+", 2);
        String command = parts[0].toLowerCase();
        String argument = parts.length > 1 ? parts[1].trim() : "";

        StringBuilder reply = new StringBuilder();
        boolean advanceTick = false;

        switch (command) {
            case "inventory":
                return map.getInventory();

            case "score":
                // If you track score, you can return it here or via player/map
                return "Current score: 100"; // Placeholder or hook into map.getScore()

            case "move":
                if (argument.isEmpty()) {
                    return "Move where? Specify a direction (north, south, east, west).";
                }
                Room currentRoom = map.getCurrentRoom();
                Exit chosenExit = null;
                for (Exit ex : currentRoom.getExits()) {
                    if (ex.getName().equalsIgnoreCase(argument)) {
                        chosenExit = ex;
                        break;
                    }
                }

                if (chosenExit == null) {
                    return "There is no exit that way.";
                }
                if (chosenExit.isLocked()) {
                    return "That exit is locked.";
                }

                map.setCurrentRoom(chosenExit.getDestination());
                reply.append("You moved ").append(argument.toLowerCase()).append(" to the ").append(map.getCurrentRoom().getName()).append(".");
                advanceTick = true;
                break;

            case "look":
                String roomName = map.getCurrentRoom().getName();

                // Match the actual room names shown in your game output
                boolean isDarkRoom = roomName.equalsIgnoreCase("corridor")
                        || roomName.equalsIgnoreCase("Security-Room")
                        || roomName.equalsIgnoreCase("Command-Deck");

                if (isDarkRoom && !map.isFlashlightOn()) {
                    return "It is pitch black in here! You need to use your flashlight to see.";
                }

                if (argument.isEmpty()) {
                    reply.append(map.getCurrentRoom().toString());
                } else {
                    boolean found = false;
                    for (Item item : map.getCurrentRoom().getItems()) {
                        if (item.getName().equalsIgnoreCase(argument)) {
                            reply.append(item.getDescription());
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        return "You don't see " + argument + " here.";
                    }
                }
                break;

            case "take":
            case "get":
                if (argument.isEmpty()) {
                    return "Take what?";
                }
                String takeResult = map.takeItem(argument);
                reply.append(takeResult);
                advanceTick = true;
                break;

            case "use":
            case "activate":
                if (argument.isEmpty()) {
                    return "Use what?";
                }

                // 1. Find the item in the player's inventory
                Item useItem = null;
                for (Item item : map.getPlayer().getInventoryItems()) {
                    if (item.getName().equalsIgnoreCase(argument)) {
                        useItem = item;
                        break;
                    }
                }

                if (useItem == null) {
                    return "You don't have " + argument + " in your inventory.";
                }

                // 2. SET IT HERE: Turn on the flashlight when the player uses it
                if (useItem.getName().equalsIgnoreCase("flashlight")) {
                    map.setFlashlightOn(true);
                    reply.append("You switch on the flashlight. Its beam cuts through the darkness.");
                } else if (useItem instanceof Key) {
                    reply.append(((Key) useItem).use(map.getCurrentRoom()));
                } else {
                    reply.append(useItem.use());
                }

                advanceTick = true;
                break;

            case "talk":
                if (argument.isEmpty()) {
                    return "Talk to who?";
                }
                // Strip leading "to " if the player typed "talk to <npc>"
                String npcName = argument.replaceFirst("(?i)^to\\s+", "").trim();

                Npc targetNpc = null;
                for (Npc n : map.getCurrentRoom().getNpcs()) {
                    if (n.getName().equalsIgnoreCase(npcName)) {
                        targetNpc = n;
                        break;
                    }
                }
                if (targetNpc == null) {
                    return "There is no " + npcName + " here to talk to.";
                }
                reply.append(targetNpc.getName()).append(" says: \"").append(targetNpc.getDialogue()).append("\"");
                advanceTick = true;
                break;

            case "toggle":
                if (argument.isEmpty()) {
                    return "Toggle what machine?";
                }
                Machine machine = map.getCurrentRoom().getMachine(argument);
                if (machine == null) {
                    return "There is no machine named " + argument + " in this room.";
                }
                machine.toggle();
                reply.append("You toggle ").append(machine.getName()).append(". It is now ").append(machine.isOn() ? "ON" : "OFF").append(".");
                advanceTick = true;
                break;

            case "wait":
                reply.append("You wait for a moment.");
                advanceTick = true;
                break;

            case "status":
                StringBuilder statusSb = new StringBuilder();
                statusSb.append("Tick: ").append(map.getTickCount()).append("\n");
                for (Map.Entry<String, Integer> entry : map.getResources().entrySet()) {
                    statusSb.append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
                }
                return statusSb.toString().trim();

            case "help":
                return "Commands: move <dir>, look [item], take <item>, use <item>, talk [to] <npc>, toggle <machine>, wait, status, quit";

            case "quit":
            case "exit":
                map.setRunning(false);
                return "Exiting game...";

            default:
                return "Unknown command. Type 'help' for options.";
        }

        // Advance simulation tick if the action required it and game is still running
        if (advanceTick && map.isRunning()) {
            String tickResult = map.tick();
            if (!tickResult.isEmpty()) {
                reply.append("\n").append(tickResult);
            }
        }

        return reply.toString().trim();
    }
}