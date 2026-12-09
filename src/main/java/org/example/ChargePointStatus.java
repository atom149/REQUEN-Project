package org.example;

public enum ChargePointStatus {
    AVAILABLE("Available"),
    OCCUPIED("Occupied"),
    OUT_OF_ORDER("Out of Order");

    private final String label;

    ChargePointStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static ChargePointStatus fromLabel(String label) {
        for (ChargePointStatus status : values()) {
            if (status.label.equalsIgnoreCase(label)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown Charge Point Status: " + label);
    }
}
