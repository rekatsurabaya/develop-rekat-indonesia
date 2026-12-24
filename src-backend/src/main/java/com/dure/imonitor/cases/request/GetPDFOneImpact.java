package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetPDFOneImpact {
	private String communityId;
	private FilterCriteriaBasedOnLocations locationFilters; 
	private Long languageId;
	private DateFilter dateFilter;

}
