package com.dure.imonitor.rasabot.response;

import com.dure.imonitor.user.pojo.CommunicationDetails;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SurveyDetailsForRasaBot {

	private Long caseId;

	private Long languageId;

	private Long surveyId;

	private String surveyName;

//	private String snatchbotUserId;

	private String surveyStatus;
	
	private CommunicationDetails communicationDetails;

}
