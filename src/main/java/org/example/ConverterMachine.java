package org.example;

public class ConverterMachine extends Machine implements Producer, Consumer {
    private String consumedResource;
    private int consumedAmount;
    private String producedResource;
    private int producedAmount;

    public ConverterMachine(String name, String description, boolean on,
                            String consumedResource, int consumedAmount,
                            String producedResource, int producedAmount) {
        super(name, description, on);
        this.consumedResource = consumedResource;
        this.consumedAmount = consumedAmount;
        this.producedResource = producedResource;
        this.producedAmount = producedAmount;
    }

    @Override
    public String getConsumedResource() {
        return consumedResource;
    }

    @Override
    public int getConsumedAmount() {
        return consumedAmount;
    }

    @Override
    public String getProducedResource() {
        return producedResource;
    }

    @Override
    public int getProducedAmount() {
        return producedAmount;
    }

    @Override
    public String tick() {
        return getName() + " converts " + consumedAmount + " " + consumedResource + " into " + producedAmount + " " + producedResource + ".";
    }
}
