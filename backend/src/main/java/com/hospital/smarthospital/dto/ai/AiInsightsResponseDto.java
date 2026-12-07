package com.hospital.smarthospital.dto.ai;

import java.util.List;
import java.util.Map;

public class AiInsightsResponseDto {
    private String engineSource;
    private String overview;
    private List<String> trends;
    private List<String> departmentWorkloadInsights;
    private List<String> managementRecommendations;
    private Map<String, Object> metricsSnapshot;

    public AiInsightsResponseDto() {}

    public String getEngineSource() { return engineSource; }
    public void setEngineSource(String engineSource) { this.engineSource = engineSource; }

    public String getOverview() { return overview; }
    public void setOverview(String overview) { this.overview = overview; }

    public List<String> getTrends() { return trends; }
    public void setTrends(List<String> trends) { this.trends = trends; }

    public List<String> getDepartmentWorkloadInsights() { return departmentWorkloadInsights; }
    public void setDepartmentWorkloadInsights(List<String> departmentWorkloadInsights) { this.departmentWorkloadInsights = departmentWorkloadInsights; }

    public List<String> getManagementRecommendations() { return managementRecommendations; }
    public void setManagementRecommendations(List<String> managementRecommendations) { this.managementRecommendations = managementRecommendations; }

    public Map<String, Object> getMetricsSnapshot() { return metricsSnapshot; }
    public void setMetricsSnapshot(Map<String, Object> metricsSnapshot) { this.metricsSnapshot = metricsSnapshot; }
}
