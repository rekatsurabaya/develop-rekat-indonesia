package com.dure.imonitor.rasabot.response;

import java.util.List;
import java.util.Map;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ReportedCasesAndSurvey {

	private Map<String,List<CaseListDetailsForServiceRasaBot>> cases;
	
	private List<SurveyDetailsForRasaBot> survey;
}

