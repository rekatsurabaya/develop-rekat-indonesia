package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.community.pojo.GlobalFilters;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class GetServiceUserDataChannelWiseRequest {
	private String communityId;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
	private Long languageId;
	
	//for Optimization
	private DateFilter dateFilter;
	private FilterCriteriaBasedOnLocations locationFilters;
	private UserRegistrationQuestionOptionData userRegistrationQuestionOptionData;
}
