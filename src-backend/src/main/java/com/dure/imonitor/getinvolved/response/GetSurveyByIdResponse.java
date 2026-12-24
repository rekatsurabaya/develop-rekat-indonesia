package com.dure.imonitor.getinvolved.response;

import java.util.List;

import com.dure.imonitor.community.pojo.RegistrationInfoFilter;
import com.dure.imonitor.getinvolved.pojo.Location;
import com.dure.imonitor.user.request.UserRegistrationQuestionOptionData;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetSurveyByIdResponse {

    private Long id;
    private String communityId;
    private Long languageId;
    private String name;
    private String status;
    private String channelType;
	private Location location;
	private String description;
	private String iconUrl;
	private Long sequenceId;
	private Boolean isSectionEnabled  = Boolean.FALSE;
	private Boolean surveyScoreFlag = Boolean.FALSE;
	private Boolean isAIspecific = Boolean.FALSE;
	
	private Boolean specialSurvey = Boolean.FALSE;// Special Survey
	
	private List<RegistrationInfoFilter> registrationInfoFilter;
	//new Design Registration Filter
	private UserRegistrationQuestionOptionData userRegistrationFilterData;
	
	private Long masterCategory ;
	
	private String categoryName;
	private Boolean enableSRVerification;
	private List<String> categoryNameList;
	private Boolean isVisibleforApp = Boolean.TRUE;
}
