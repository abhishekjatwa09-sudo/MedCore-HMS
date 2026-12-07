package com.hospital.smarthospital.dto.department;

import jakarta.validation.constraints.NotBlank;

public class DepartmentDto {
    private Long id;

    @NotBlank(message = "Department name is required")
    private String name;

    @NotBlank(message = "Department code is required (e.g. CARD, NEUR)")
    private String code;

    private String description;
    private String headDoctorName;
    private String location;
    private boolean active = true;
    private long doctorCount = 0;

    public DepartmentDto() {}

    public DepartmentDto(Long id, String name, String code, String description, String headDoctorName, String location, boolean active, long doctorCount) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.description = description;
        this.headDoctorName = headDoctorName;
        this.location = location;
        this.active = active;
        this.doctorCount = doctorCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHeadDoctorName() {
        return headDoctorName;
    }

    public void setHeadDoctorName(String headDoctorName) {
        this.headDoctorName = headDoctorName;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public long getDoctorCount() {
        return doctorCount;
    }

    public void setDoctorCount(long doctorCount) {
        this.doctorCount = doctorCount;
    }
}
