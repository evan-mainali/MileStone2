package org.example; // Make sure this matches your project's package structure (e.g., org.uob.a2.loader or org.example)

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class MapLoader {
    private String layoutFile;
    private String contentFile;

    public MapLoader(String layoutFile, String contentFile) {
        this.layoutFile = layoutFile;
        this.contentFile = contentFile;
    }

    public GameMap load() throws IOException, MapFileException {
        if (!Files.exists(Paths.get(layoutFile))) {
            throw new IOException("Layout file not found: " + layoutFile);
        }
        if (!Files.exists(Paths.get(contentFile))) {
            throw new IOException("Content file not found: " + contentFile);
        }

        Map<String, Room> rooms = new HashMap<>();
        Map<String, String> lockedRooms = new HashMap<>();   // roomID -> slotName
        Map<String, Room> slotToRoom = new HashMap<>();       // slotName -> Room
        Map<String, String> slotAliases = new HashMap<>();    // customName -> canonicalSlotName (and vice versa)
        String startRoomId = null;
        int slotCounter = 0;

        List<String> layoutLines = Files.readAllLines(Paths.get(layoutFile));

        for (String line : layoutLines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split("\\s+");
            if (parts.length == 0) continue;
            String keyword = parts[0].toUpperCase();

            switch (keyword) {
                case "ROOM":
                    if (parts.length < 2) throw new MapFileException("Invalid ROOM line.");
                    rooms.put(parts[1], new Room(parts[1], ""));
                    break;

                case "START":
                    if (parts.length < 2) throw new MapFileException("Invalid START line.");
                    startRoomId = parts[1];
                    break;

                case "EXIT":
                    if (parts.length < 4) throw new MapFileException("Invalid EXIT line.");
                    Room fromRoom = rooms.get(parts[1]);
                    Room toRoom = rooms.get(parts[3]);
                    if (fromRoom == null || toRoom == null) {
                        throw new MapFileException("Unknown room in EXIT.");
                    }
                    Exit exit = new Exit(parts[2].toLowerCase(), fromRoom, toRoom, false, null);
                    fromRoom.addExit(exit);
                    break;

                case "LOCKED":
                    if (parts.length < 3) throw new MapFileException("Invalid LOCKED line.");
                    lockedRooms.put(parts[1], parts[2]);
                    break;

                case "ITEM_SLOT":
                    if (parts.length < 2) throw new MapFileException("Invalid ITEM_SLOT line.");
                    Room targetRoom = rooms.get(parts[1]);
                    if (targetRoom == null) throw new MapFileException("Unknown room in ITEM_SLOT.");

                    String indexedSlotName = "ITEM_SLOT_" + slotCounter++;
                    slotToRoom.put(indexedSlotName, targetRoom);

                    if (parts.length >= 3) {
                        String customSlotName = parts[2];
                        slotToRoom.put(customSlotName, targetRoom);
                        slotAliases.put(customSlotName, indexedSlotName);
                        slotAliases.put(indexedSlotName, customSlotName);
                    }
                    break;

                case "NPC_SLOT":
                    if (parts.length < 2) throw new MapFileException("Invalid NPC_SLOT line.");
                    break;

                default:
                    throw new MapFileException("Unknown layout keyword: " + keyword);
            }
        }

        if (startRoomId == null || !rooms.containsKey(startRoomId)) {
            throw new MapFileException("Missing or invalid START room.");
        }

        GameMap gameMap = new GameMap(rooms.get(startRoomId));
        List<String> contentLines = Files.readAllLines(Paths.get(contentFile));

        for (String line : contentLines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }

            String[] parts = line.split(";");
            for (int j = 0; j < parts.length; j++) {
                parts[j] = parts[j].trim();
            }
            if (parts.length == 0) continue;
            String keyword = parts[0].toUpperCase();

            switch (keyword) {
                case "ROOM":
                    if (parts.length < 4) throw new MapFileException("Invalid CONTENT ROOM line.");
                    Room room = rooms.get(parts[1]);
                    if (room == null) throw new MapFileException("Unknown room ID: " + parts[1]);
                    room.setName(parts[2]);
                    room.setDescription(parts[3]);
                    break;

                case "ITEM":
                    if (parts.length < 5) throw new MapFileException("Invalid CONTENT ITEM line.");
                    String slotOrId = parts[1];
                    String itemName = parts[2];
                    String itemDesc = parts[3];
                    String useText = parts[4];

                    Room itemRoom = slotToRoom.get(slotOrId);
                    if (itemRoom == null) {
                        itemRoom = rooms.get(slotOrId);
                    }
                    if (itemRoom == null) {
                        throw new MapFileException("Unknown item slot or room: " + slotOrId);
                    }

                    // Check if this slot (or its alias) unlocks any room
                    String alias = slotAliases.get(slotOrId);
                    String lockedRoomId = null;
                    for (Map.Entry<String, String> entry : lockedRooms.entrySet()) {
                        String lockSlot = entry.getValue();
                        if (lockSlot.equals(slotOrId) || (alias != null && lockSlot.equals(alias))) {
                            lockedRoomId = entry.getKey();
                            break;
                        }
                    }

                    if (lockedRoomId != null) {
                        Room targetLockedRoom = rooms.get(lockedRoomId);
                        List<Exit> exitsToUnlock = new ArrayList<>();
                        for (Room rm : rooms.values()) {
                            for (Exit ex : rm.getExits()) {
                                if (ex.getDestination().equals(targetLockedRoom)) {
                                    ex.setLocked(true);
                                    exitsToUnlock.add(ex);
                                }
                            }
                        }
                        Key keyItem = new Key(itemName, itemDesc, itemRoom, useText, exitsToUnlock);
                        itemRoom.addItem(keyItem);
                    } else {
                        Item regularItem = new Item(itemName, itemDesc, itemRoom, useText);
                        itemRoom.addItem(regularItem);
                    }
                    break;

                case "NPC":
                    if (parts.length < 4) throw new MapFileException("Invalid CONTENT NPC line.");
                    Room npcRoom = rooms.get(parts[1]);
                    if (npcRoom == null) throw new MapFileException("Unknown room for NPC: " + parts[1]);
                    Npc npc = new Npc(parts[2], parts[3]);
                    npcRoom.addNpc(npc);
                    break;

                case "MACHINE":
                    if (parts.length < 7) throw new MapFileException("Invalid MACHINE line.");
                    Room machineRoom = rooms.get(parts[1]);
                    if (machineRoom == null) throw new MapFileException("Unknown room for machine: " + parts[1]);

                    String machineType = parts[2].toUpperCase();
                    String machineName = parts[3];
                    String machineDesc = parts[4];
                    boolean machineState = parts[5].equalsIgnoreCase("ON");

                    Machine machine;
                    if (machineType.equals("PRODUCER")) {
                        machine = new ProducerMachine(machineName, machineDesc, machineState, parts[6], Integer.parseInt(parts[7]));
                    } else if (machineType.equals("CONSUMER")) {
                        machine = new ConsumerMachine(machineName, machineDesc, machineState, parts[6], Integer.parseInt(parts[7]));
                    } else if (machineType.equals("CONVERTER")) {
                        machine = new ConverterMachine(machineName, machineDesc, machineState, parts[6], Integer.parseInt(parts[7]), parts[8], Integer.parseInt(parts[9]));
                    } else {
                        throw new MapFileException("Unknown machine type: " + machineType);
                    }

                    machineRoom.addMachine(machine);
                    gameMap.addMachine(machine);
                    break;

                case "RESOURCE":
                    if (parts.length < 3) throw new MapFileException("Invalid RESOURCE line.");
                    gameMap.setResource(parts[1], Integer.parseInt(parts[2]));
                    break;

                default:
                    throw new MapFileException("Unknown content keyword: " + keyword);
            }
        }


        for (String lockedId : lockedRooms.keySet()) {
            Room lockedRoomObj = rooms.get(lockedId);
            for (Room rm : rooms.values()) {
                for (Exit ex : rm.getExits()) {
                    if (ex.getDestination().equals(lockedRoomObj)) {
                        ex.setLocked(true);
                    }
                }
            }
        }

        return gameMap;
    }
}