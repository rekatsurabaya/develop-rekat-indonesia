package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionIdOptionMapServiceWise;

import lombok.Data;

@Data
public class GetServiceIndicatorDataWithGlobalFiltersResponse {
	private String communityId;
	private Long serviceId;
	private List<QuestionIdOptionMapServiceWise> questionIdOptionMapServiceWiseList;
	
	
}
