package org.example;

import java.util.List;

public class Key extends Item {
    private List<Exit> targetExits;

    public Key(String name, String description, Room usedIn, String usedText, List<Exit> targetExits) {
        super(name, description, usedIn, usedText);
        this.targetExits = targetExits;
    }

    // Update use to accept the player's current room
    public String use(Room currentRoom) {
        String roomId = currentRoom.getName(); // Checks against the room name/ID

        // Check restrictions based on item name
        if (getName().equalsIgnoreCase("passcode")) {
            if (!roomId.equalsIgnoreCase("R2") && !roomId.equalsIgnoreCase("storage")) {
                return "You must be in R2 to use the passcode.";
            }
        } else if (getName().equalsIgnoreCase("keycard")) {
            if (!roomId.equalsIgnoreCase("R0") && !roomId.equalsIgnoreCase("hub")) {
                return "You must be in R0 to use the keycard.";
            }
        }

        if (targetExits != null) {
            for (Exit ex : targetExits) {
                ex.setLocked(false);
            }
        }
        return getUsedText();
    }
}