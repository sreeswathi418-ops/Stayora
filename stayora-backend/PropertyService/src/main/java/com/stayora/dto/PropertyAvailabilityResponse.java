package com.stayora.dto;

public class PropertyAvailabilityResponse {
    private int availability;
    private int guestsAllowed;

    public PropertyAvailabilityResponse() {
    }

    public PropertyAvailabilityResponse(int availability, int guestsAllowed) {
        this.availability = availability;
        this.guestsAllowed = guestsAllowed;
    }

    public int getAvailability() {
        return availability;
    }

    public void setAvailability(int availability) {
        this.availability = availability;
    }

    public int getGuestsAllowed() {
        return guestsAllowed;
    }

    public void setGuestsAllowed(int guestsAllowed) {
        this.guestsAllowed = guestsAllowed;
    }
}
