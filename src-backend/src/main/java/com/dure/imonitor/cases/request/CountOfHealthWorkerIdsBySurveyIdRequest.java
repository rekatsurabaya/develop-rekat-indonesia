package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class CountOfHealthWorkerIdsBySurveyIdRequest {
	private String communityId;
	private Long languageId;
	private Boolean limitToApply = Boolean.FALSE;
	private Integer limitFrom;
	private Integer limitTo;
	
	private DateFilter dateFilter;
	private FilterCriteriaBasedOnLocations locationFilters; 
	
}
