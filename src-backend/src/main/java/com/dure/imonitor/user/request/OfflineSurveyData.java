package com.dure.imonitor.user.request;

import java.util.LinkedList;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;

import lombok.Data;

@Data
public class OfflineSurveyData {

	// private List<SurveyData>surveyDataList;
	private String communityId;
	
    private Long languageId;
    
    private Long sectionId;
    
    private Long surveyId;
    
	private String offlineDate;
	
    private Long userId;
    
    private LinkedList<QuestionResponse> questionResponse;
    
    private NearmeCaseIdDetails nearmeCaseIdDetails;
    
    private UserDetails userDetails;
    
    private Long healthWorkerId;
    private String healthWorkerUserName;
    
    private String surveyStatus;
}
