package com.dure.imonitor.cases.response;

import java.util.HashMap;
import java.util.Map;

import lombok.Data;

@Data
public class RegionMapStatsDashboardResponse {

	private String locationName;

	Map<String,Integer> questionResponses = new HashMap<>();
	
}
