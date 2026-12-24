package com.dure.imonitor.opendashboard.response;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;

@Data
public class CasesOptionResponseDetails {
	private Long questionId;
	private String name;
	private Map<String, Long> optionCounts=new LinkedHashMap<>();
	private String chartType;
		

}

