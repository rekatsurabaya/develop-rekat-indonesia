package com.dure.imonitor.opendashboard.model;

import java.util.Map;
import java.util.Set;

import lombok.Data;
@Data
public class SubCountyOptionResponse {
	private Set<Long> SubQuestionIds;
	private Map<Integer, String> optionMap;
	private Map<String, String> serviceOptionMap;
	private Set<Long> questionIdForFilter;
}
