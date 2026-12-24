package com.dure.imonitor.getinvolved.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetSurveySectionQuestionsBySectionIdResponse {

    private String communityId;
    private Long surveyId;
    private Long languageId;
    private Long sectionId;
    private String sectionName;
    List<SurveyQuestionnaireResponse> questionnaire;
	private String surveyName;
	//private String questionIndicator;
	
	public GetSurveySectionQuestionsBySectionIdResponse(String communityId,Long surveyId,Long languageId,Long sectionId,String sectionName,List<SurveyQuestionnaireResponse> questionnaire) {
		
		this.communityId = communityId;
		this.surveyId = surveyId;
		this.languageId = languageId;
		this.sectionId=sectionId;
		this.sectionName = sectionName;
		this.questionnaire = questionnaire;
	}
}
