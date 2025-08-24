package dev.ndbagal;

public class Measurement {
    private final String station;
    private final double value;

    // Construct from "station;temp" split parts
    public Measurement(String[] parts) {
        this.station = parts[0];
        this.value = Double.parseDouble(parts[1]);
    }

    public String station() {
        return station;
    }

    public double value() {
        return value;
    }

    @Override
    public String toString() {
        return station + "=" + value;
    }
}