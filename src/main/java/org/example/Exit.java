package org.example;

public class Exit {
    private String name;
    private Room source;
    private Room destination;
    private boolean locked;
    private Item key;

    public Exit(String name, Room source, Room destination, boolean locked, Item key) {
        this.name = name != null ? name.toLowerCase() : "";
        this.source = source;
        this.destination = destination;
        this.locked = locked;
        this.key = key;
    }

    public Exit(String name, Room destination, boolean locked) {
        this.name = name != null ? name.toLowerCase() : "";
        this.destination = destination;
        this.locked = locked;
        this.source = null;
        this.key = null;
    }

    public String getName() {
        return name;
    }

    public Room getSource() {
        return source;
    }

    public Room getDestination() {
        return destination;
    }

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public Item getKey() {
        return key;
    }

    public void setKey(Item key) {
        this.key = key;
    }
}