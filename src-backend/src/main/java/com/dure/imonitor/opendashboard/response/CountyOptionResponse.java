package com.dure.imonitor.opendashboard.response;

import java.util.Map;
import java.util.Set;

import lombok.Data;
@Data
public class CountyOptionResponse {
	private Set<Long> questionIds;
	private Map<Integer, String> optionMap;
	private Map<String, String> serviceOptionMap;

}
