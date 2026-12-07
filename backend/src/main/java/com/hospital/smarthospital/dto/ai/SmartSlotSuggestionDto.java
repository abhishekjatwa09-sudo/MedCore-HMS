package com.hospital.smarthospital.dto.ai;

import com.hospital.smarthospital.dto.appointment.SlotDto;
import java.time.LocalDate;
import java.util.List;

public class SmartSlotSuggestionDto {
    private Long doctorId;
    private String doctorName;
    private String departmentName;
    private LocalDate suggestedDate;
    private List<SlotDto> recommendedSlots;
    private String reasoning;
    private String engineSource;

    public SmartSlotSuggestionDto() {}

    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }

    public LocalDate getSuggestedDate() { return suggestedDate; }
    public void setSuggestedDate(LocalDate suggestedDate) { this.suggestedDate = suggestedDate; }

    public List<SlotDto> getRecommendedSlots() { return recommendedSlots; }
    public void setRecommendedSlots(List<SlotDto> recommendedSlots) { this.recommendedSlots = recommendedSlots; }

    public String getReasoning() { return reasoning; }
    public void setReasoning(String reasoning) { this.reasoning = reasoning; }

    public String getEngineSource() { return engineSource; }
    public void setEngineSource(String engineSource) { this.engineSource = engineSource; }
}
