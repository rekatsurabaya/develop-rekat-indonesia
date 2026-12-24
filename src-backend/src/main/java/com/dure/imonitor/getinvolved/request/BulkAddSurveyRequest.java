package com.dure.imonitor.getinvolved.request;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.SurveyList;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.Data;

@Data
public class BulkAddSurveyRequest {

    private String communityId;
    private List<SurveyList> surveyList;

	private List<RegistrationInfoFilter> registrationInfoFilter;
	//new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;

}
