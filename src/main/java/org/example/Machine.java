package org.example;

public abstract class Machine extends GameObject implements Tickable {
    private boolean on;

    public Machine(String name, String description, boolean on) {
        super(name, description);
        this.on = on;
    }

    public boolean isOn() {
        return on;
    }

    public void setOn(boolean on) {
        this.on = on;
    }

    public void toggle() {
        this.on = !this.on;
    }
}