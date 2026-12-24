package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCaseSetSurveyByCommunityIdResponse {

	private Long userId;
	private String userName;
	private Long caseSetSurveyId;
	private Long surveyId;
	private Long sectionId;

}
