package com.dure.imonitor.getinvolved.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.sf.json.JSONObject;

@Data
@AllArgsConstructor
public class GetQuestionsBySurveyAndSectionIdForAllLanguageResponse {

	public GetQuestionsBySurveyAndSectionIdForAllLanguageResponse() {
		
	}

	private JSONObject responseObject;
}
