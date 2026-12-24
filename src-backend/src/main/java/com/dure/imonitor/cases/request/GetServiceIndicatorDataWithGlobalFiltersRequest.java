package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionIdOptionMapServiceWise;
import com.dure.imonitor.cases.pojo.QuestionIdOptionMapUserWise;

import lombok.Data;

@Data
public class GetServiceIndicatorDataWithGlobalFiltersRequest {
	private String communityId;
	private Long serviceId;
	private List<QuestionIdOptionMapServiceWise> questionIdOptionMapServiceWiseList;
	private List<QuestionIdOptionMapUserWise> questionIdOptionMapUserWiseList;
	private FilterCriteriaBasedOnLocations filterCriteriaBasedOnLocations;
}
