package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.RegistrationInfoFilter;

import lombok.Data;

@Data
public class GetDemographicProfileContentRequest {
	
	private String communityId;
	private Integer languageId;
	
	private DateFilter dateFilter;
	
	private List<RegistrationInfoFilter> registrationInfoFilter;
	
	private FilterCriteriaBasedOnLocations locationFilters; 
	
	private Boolean isDefaultFilters = Boolean.TRUE;
	
    private Long roleId;
    
    private Boolean isExtensionChatQuestion = Boolean.FALSE;

}
