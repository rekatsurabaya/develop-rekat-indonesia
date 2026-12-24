package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.SurveyDetails;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class EditSurveyRequest {

    private String communityId;
    private Long surveyId;
    private List<SurveyDetails> surveyDetailsList;
    
	private List<RegistrationInfoFilter> registrationInfoFilter;
	//new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;

}
