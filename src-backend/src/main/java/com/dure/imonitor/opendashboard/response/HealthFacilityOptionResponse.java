package com.dure.imonitor.opendashboard.response;

import java.util.Map;
import java.util.Set;

import lombok.Data;
@Data
public class HealthFacilityOptionResponse {
	private Set<Long> questionId;
	private Map<String, String> optionMap;
	

}
