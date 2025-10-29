package com.agro.equipmentrental.dto;


public class EquipmentDto {

    private String title;
    private String description;
    private double rentalRate;
    private boolean available;


    public EquipmentDto() {}
    public EquipmentDto(String title, String description, double rentalRate, boolean available) {
        this.title = title;
        this.description = description;
        this.rentalRate = rentalRate;
        this.available = available;
    }


    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }

    public double getRentalRate() {
        return rentalRate;
    }
    public void setRentalRate(double rentalRate) {
        this.rentalRate = rentalRate;
    }

    public boolean isAvailable() {
        return available;
    }
    public void setAvailable(boolean available) {
        this.available = available;
    }
}
