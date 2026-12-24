package com.dure.imonitor.nearme.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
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
public class GetNearmeWiseIndicatorCasesCountRequest {
	
	private String communityId;
    private List<IndicatorQuestionMapping> indicatorQuestionsMapping;
	private FilterCriteriaBasedOnLocations locationFilters; 
	private DateFilter dateFilter;
	private Boolean isDefaultFilters = Boolean.TRUE;
    private Long roleId;
    private UserRegistrationQuestionOptionData userRegistrationFilterData;
    private List<Long> nearmeFilters;
    private DataSourceFilter dataSourceFilter;
    

}
