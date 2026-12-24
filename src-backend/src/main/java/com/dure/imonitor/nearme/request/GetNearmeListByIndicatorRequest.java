package com.dure.imonitor.nearme.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.IndicatorQuestionMapping;
import com.dure.imonitor.cases.request.FilterCriteriaBasedOnLocations;
import com.dure.imonitor.community.pojo.DateFilter;

import lombok.Data;

@Data
public class GetNearmeListByIndicatorRequest {

	private String communityId;
	private List<IndicatorQuestionMapping> indicatorQuestionsMapping;
	private FilterCriteriaBasedOnLocations locationFilters; 
	private DateFilter dateFilter;
}
