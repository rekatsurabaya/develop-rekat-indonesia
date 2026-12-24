package com.dure.imonitor.opendashboard.request;

import com.dure.imonitor.opendashboard.pojo.GlobalFilter;

import lombok.Data;

@Data
public class SurveyRequest {
	private String communityId;
	private Long surveyId;
	private Long languageId;
	private GlobalFilter globalFilters;

}
