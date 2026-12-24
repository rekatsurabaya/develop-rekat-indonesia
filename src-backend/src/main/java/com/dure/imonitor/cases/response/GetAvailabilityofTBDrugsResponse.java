package com.dure.imonitor.cases.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetAvailabilityofTBDrugsResponse {
    private Map<String, Long> provinceCount;
    private Long surveyCount;
    private Map<String, Long> districtCount;
    private Map<String, Long> healthFacilityCount;
    private Map<String, Long> identifierCount;
    private Map<String, Map<String, Long>> complexIdentifierCounts;
    private Long distinctUserCount;
}