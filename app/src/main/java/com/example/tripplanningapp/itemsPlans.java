package com.example.tripplanningapp;

public class itemsPlans {
    private String id;
    private String title;
    private String city;
    private long date;
    private String category;
    private boolean priorityHigh;
    private boolean booked;
    private String notes;

    public itemsPlans() {}

    public itemsPlans(String id, String title, String city, long date, String category, boolean priorityHigh, boolean booked, String notes) {
        this.id = id;
        this.title = title;
        this.city = city;
        this.date = date;
        this.category = category;
        this.priorityHigh = priorityHigh;
        this.booked = booked;
        this.notes = notes;
    }

    public boolean isBooked() {
        return booked;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public boolean isPriorityHigh() {
        return priorityHigh;
    }

    public void setPriorityHigh(boolean priorityHigh) {
        this.priorityHigh = priorityHigh;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public long getDate() {
        return date;
    }

    public void setDate(long date) {
        this.date = date;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
