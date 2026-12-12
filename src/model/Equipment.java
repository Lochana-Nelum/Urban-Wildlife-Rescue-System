package model;

public class Equipment {

    private String equipmentId;
    private String equipmentName;
    private String description;
    private int quantity;
    private boolean available;

    //Constructor
    public Equipment(String equipmentId, String equipmentName, String description, int quantity, boolean available) {

        if (equipmentId == null || equipmentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment ID is required");
        }

        if (equipmentName == null || equipmentName.trim().isEmpty()) {
            throw new IllegalArgumentException("Equipment Name is required");
        }

        if (quantity < 0){
            throw new IllegalArgumentException("Equipment quantity cannot be negative");
        }

        this.equipmentId = equipmentId;
        this.equipmentName = equipmentName;
        this.description = description;
        this.quantity = quantity;
        this.available = available;
    }

    //Getters
    public String getEquipmentId() {
        return equipmentId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public String getDescription() {
        return description;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isAvailable() {
        return available;
    }

    //Setters
    public void setDescription(String description) {
        this.description = description;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public void setQuantity(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Equipment quantity cannot be negative");
        }

        this.quantity = quantity;
    }

}
