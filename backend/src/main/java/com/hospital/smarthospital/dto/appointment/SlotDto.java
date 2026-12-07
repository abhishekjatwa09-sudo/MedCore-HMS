package com.hospital.smarthospital.dto.appointment;

import java.time.LocalTime;

public class SlotDto {
    private LocalTime time;
    private String formattedTime;
    private boolean available;

    public SlotDto() {}

    public SlotDto(LocalTime time, boolean available) {
        this.time = time;
        this.formattedTime = time.toString();
        this.available = available;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getFormattedTime() {
        return formattedTime;
    }

    public void setFormattedTime(String formattedTime) {
        this.formattedTime = formattedTime;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
