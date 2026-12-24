package com.dure.imonitor.cases.request;

import java.util.Date;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetGraphStatsCountUserWiseRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "LanguageId cannot be null")
	private Long languageId;
	
	@NotNull(message = "Number of days cannot be null")
	private Integer givenDays;
	
	private FilterCriteriaBasedOnLocations locationFilters; 
	
	private Date to;
	
	private Boolean top3=Boolean.FALSE;
}
