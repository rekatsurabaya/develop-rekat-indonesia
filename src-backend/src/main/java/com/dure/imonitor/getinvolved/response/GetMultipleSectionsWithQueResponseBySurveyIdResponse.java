package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetMultipleSectionsWithQueResponseBySurveyIdResponse {
	 	private String communityId;
	    private Long surveyId;
	    private Long languageId;
	    private Long sectionId;
	    private String sectionName;
		private List<SurveyQuestionnaireResponse> questionnaire;
}
