package com.dure.imonitor.rasabot.response;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class NonReportedCasesAndSurvey {

	private List<MasterServiceDetailsResponse> cases;
	
	private List<MasterSurveyDetailsResponse> survey;
}
