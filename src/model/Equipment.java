package model;

public class Equipment {

    private final String equipmentId;
    private final String equipmentName;
    private String description;
    private int quantity;
    private boolean available;

    // Constructor
    public Equipment(
            String equipmentId,
            String equipmentName,
            String description,
            int quantity,
            boolean available) {

        if (equipmentId == null || equipmentId.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Equipment ID is required");
        }

        if (equipmentName == null || equipmentName.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Equipment Name is required");
        }

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Equipment quantity cannot be negative");
        }

        this.equipmentId = equipmentId.trim();
        this.equipmentName = equipmentName.trim();
        this.description = description;
        this.quantity = quantity;
        this.available = available;
    }

    // Getters

    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public synchronized String getDescription() {
        return description;
    }

    public synchronized int getQuantity() {
        return quantity;
    }

    public synchronized boolean isAvailable() {
        return available && quantity > 0;
    }

    // Setters

    public synchronized void setDescription(String description) {
        this.description = description;
    }

    public synchronized void setAvailable(boolean available) {
        this.available = available;
    }

    public synchronized void setQuantity(int quantity) {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                    "Equipment quantity cannot be negative");
        }

        this.quantity = quantity;
    }

    // Display equipment information
    @Override
    public synchronized String toString() {

        return "Equipment ID: " + equipmentId
                + "\nEquipment Name: " + equipmentName
                + "\nDescription: " + description
                + "\nQuantity: " + quantity
                + "\nAvailable: " + isAvailable();
    }
}