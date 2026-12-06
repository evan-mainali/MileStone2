package org.example;

public class Npc extends GameObject {
    private String dialogue;

    public Npc(String name, String description, String dialogue) {
        super(name, description);
        this.dialogue = dialogue;
    }

    public Npc(String name, String dialogue) {
        super(name, "");
        this.dialogue = dialogue;
    }

    public String getDialogue() {
        return dialogue;
    }

    public void setDialogue(String dialogue) {
        this.dialogue = dialogue;
    }
}
