package org.example;


public class Item extends GameObject {
    private Room usedIn;
    private String usedText;

    public Item(String name, String description, Room usedIn, String usedText) {
        super(name, description);
        this.usedIn = usedIn;
        this.usedText = usedText;
    }

    public Room getUsedIn() {
        return usedIn;
    }

    public String getUsedText() {
        return usedText;
    }

    public String use() {
        return usedText;
    }
}

