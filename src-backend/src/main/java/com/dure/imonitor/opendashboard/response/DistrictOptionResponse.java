package com.dure.imonitor.opendashboard.response;

import java.util.Map;
import java.util.Set;

import lombok.Data;

@Data
public class DistrictOptionResponse {
	private Set<Long> questionIds;
	private Map<String, String> optionMap;

}
