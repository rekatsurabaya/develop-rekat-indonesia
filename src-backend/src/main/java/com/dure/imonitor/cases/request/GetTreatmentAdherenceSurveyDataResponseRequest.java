package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetTreatmentAdherenceSurveyDataResponseRequest {
	
	private String communityId;
	
	private Integer languageId;
	
	private Long surveyId;
	
	private Boolean is15days;
	
	private Long roleId;
	
	private GlobalFilters globalFilters;
	
	private Boolean isDefaultFilters = Boolean.TRUE;

}
