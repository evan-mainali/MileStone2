package org.example;

public class ProducerMachine extends Machine implements Producer {
    private String resource;
    private int amount;

    public ProducerMachine(String name, String description, boolean on, String resource, int amount) {
        super(name, description, on);
        this.resource = resource;
        this.amount = amount;
    }

    @Override
    public String getProducedResource() {
        return resource;
    }

    @Override
    public int getProducedAmount() {
        return amount;
    }

    @Override
    public String tick() {
        return getName() + " produces " + amount + " " + resource + ".";
    }
}
