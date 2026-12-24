package com.dure.imonitor.cases.response;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data

public class IndicatorResponse {
	@JsonInclude(Include. NON_NULL)
	private Long surveyId;
	@JsonInclude(Include. NON_NULL)
	private String surveyName;
	@JsonInclude(Include. NON_NULL)
	private Long serviceId;
	@JsonInclude(Include. NON_NULL)
	private String serviceName;
	private Set<QuestionResponseCount> data = new HashSet<QuestionResponseCount>();
	
	private Map<String, Integer> channelCount = new HashMap<String, Integer>();
}