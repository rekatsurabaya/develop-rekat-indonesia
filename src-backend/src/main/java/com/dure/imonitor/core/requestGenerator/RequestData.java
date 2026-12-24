package com.dure.imonitor.core.requestGenerator;

import java.util.Map;

import lombok.Data;

@Data
public class RequestData {
	
	private Long dailyJobId;

	private String timeDuration;
	
	private Map<Integer, String> optionMap;
  
	private Map<Integer, String> medicineMap;
	
	private Map<Integer, String> colorMap;	
}
