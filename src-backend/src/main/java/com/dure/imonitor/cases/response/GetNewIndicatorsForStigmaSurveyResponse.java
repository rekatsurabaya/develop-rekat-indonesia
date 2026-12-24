package com.dure.imonitor.cases.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetNewIndicatorsForStigmaSurveyResponse {
	
	private Long distinctUserCount;
	private Map<String, Map<String, Long>> identifierOptionCount;
	private Map<String, Long> identifierResponseCount;
	
}
