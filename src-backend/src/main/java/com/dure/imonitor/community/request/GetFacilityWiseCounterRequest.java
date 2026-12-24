package com.dure.imonitor.community.request;

import java.util.List;

import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DataSourceFilter;
import com.dure.imonitor.community.pojo.DateFilter;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetFacilityWiseCounterRequest {

	private String communityId;

	private DateFilter dateFilter;
	
	private FilterCriteriaBasedOnLocations locationFilters;
	
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;
    private List<Long> nearmeFilters;
    private DataSourceFilter dataSourceFilter;
    private List<Long> serviceIds;
	/** Top-level Project filter for CLM widgets (omit / empty = All projects) */
	private List<Long> projectIds;
	private Boolean assistedModelFlag;
	private Boolean isIndexUser;


}
