package com.dure.imonitor.user.request;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;

@Data
public class SurveyData {

	private String communityId;
	
    private Long languageId;
    
    private Long sectionId;
    
    private Long surveyId;
    
	@JsonFormat(pattern = Constants.DATE_FORMAT)
    private Date offlineDate;
	
    private Long userId;
    
    private List<QuestionResponse> questionResponse;
    
    private NearmeCaseIdDetails nearmeCaseIdDetails;
    
    private UserDetails userDetails;

	
}
