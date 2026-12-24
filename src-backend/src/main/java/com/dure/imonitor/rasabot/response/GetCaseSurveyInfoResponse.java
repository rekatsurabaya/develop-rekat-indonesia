package com.dure.imonitor.rasabot.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetCaseSurveyInfoResponse {

	private Long userId;
	
	private String communityId;
	
	private String socialUID;
	
	private ReportedCasesAndSurvey reported;
	
	private NonReportedCasesAndSurvey nonReported;
	

}
