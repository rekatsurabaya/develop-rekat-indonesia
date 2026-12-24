package com.dure.imonitor.getinvolved.response;

import java.util.List;
import java.util.Set;

import lombok.Data;

@Data
public class SurveyBasedOnRegistrationResponse {

	private Boolean showPopup = Boolean.FALSE;
	private Set<Long> surveyList;
	private Set<Long> alreadyRaisedSurvey;
	private List<GetSurveyByCommunityIdResponse> alreadyRaisedSurveyList;
	private List<GetSurveyByCommunityIdResponse> pendingSurveyList;
}
