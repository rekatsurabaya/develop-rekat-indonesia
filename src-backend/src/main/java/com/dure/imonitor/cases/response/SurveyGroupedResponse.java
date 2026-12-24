package com.dure.imonitor.cases.response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SurveyGroupedResponse {
   
    private LinkedHashMap<String, List<CaseSetSurveyDTO>> groupedCases;
    
    private Map<String, Long> otherStatusCounts;

    // Getters and setters
    public LinkedHashMap<String, List<CaseSetSurveyDTO>> getGroupedCases() {
        return groupedCases;
    }

    public void setGroupedCases(LinkedHashMap<String, List<CaseSetSurveyDTO>> groupedCases) {
        this.groupedCases = groupedCases;
    }

    public Map<String, Long> getOtherStatusCounts() {
        return otherStatusCounts;
    }

    public void setOtherStatusCounts(Map<String, Long> otherStatusCounts) {
        this.otherStatusCounts = otherStatusCounts;
    }
}