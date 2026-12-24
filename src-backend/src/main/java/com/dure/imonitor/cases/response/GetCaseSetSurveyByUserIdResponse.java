package com.dure.imonitor.cases.response;

import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCaseSetSurveyByUserIdResponse {

	private String userName;
	private Long caseSetSurveyId;
	private Long surveyId;
	private Long sectionId;	
	private Boolean multipleSection;
	private String surveyStatus;
	private String surveyName;
	public GetCaseSetSurveyByUserIdResponse(String userName, Long caseSetSurveyId, Long surveyId, Long sectionId,
			Date createdAt, LinkedList<Long> sectionIds,String surveyName) {
		super();
		this.userName = userName;
		this.caseSetSurveyId = caseSetSurveyId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.createdAt = createdAt;
		this.sectionIds = sectionIds;
		this.surveyName=surveyName;

		
	}
	private Date createdAt;
	private LinkedList<Long> sectionIds;
	private Map<String,Integer> scoreDetails=new HashMap<String,Integer>();

	
	public GetCaseSetSurveyByUserIdResponse(String userName, Long caseSetSurveyId, Long surveyId, Long sectionId,
			Date createdAt, LinkedList<Long> sectionIds,Boolean multipleSection,String surveyName) {
		super();
		this.userName = userName;
		this.caseSetSurveyId = caseSetSurveyId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.createdAt = createdAt;
		this.sectionIds = sectionIds;
		this.multipleSection=multipleSection;
		this.surveyName=surveyName;
	}
}
