package com.airporttracker.model;

/**
 * Enumeration of flight directions relative to an airport
 */
public enum FlightDirection {
    INBOUND("Inbound"),
    OUTBOUND("Outbound"),
    TRANSIT("Transit");

    private final String displayName;

    FlightDirection(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}