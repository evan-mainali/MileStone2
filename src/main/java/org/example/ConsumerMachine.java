package org.example;

public class ConsumerMachine extends Machine implements Consumer {
    private String resource;
    private int amount;

    public ConsumerMachine(String name, String description, boolean on, String resource, int amount) {
        super(name, description, on);
        this.resource = resource;
        this.amount = amount;
    }

    @Override
    public String getConsumedResource() {
        return resource;
    }

    @Override
    public int getConsumedAmount() {
        return amount;
    }

    @Override
    public String tick() {
        return getName() + " consumes " + amount + " " + resource + ".";
    }
}
