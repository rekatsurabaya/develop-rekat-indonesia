package com.dure.imonitor.cases.request;

import java.util.List;

import lombok.Data;

@Data
public class SurveyIndicatorDataRequest {
	private String communityId;
	private List<Long> surveyIds;
	private Long languageId;
}
