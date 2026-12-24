package com.dure.imonitor.cases.request;

import java.util.LinkedList;

import org.springframework.data.annotation.Transient;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddCaseSetSurveyRequest {
	
	private Long id;

	@NotNull(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

	@NotNull(message = "UserId cannot be blank")
	private Long userId;

	@NotNull(message = "SurveyId cannot be blank")
	private Long surveyId;

	@NotNull(message = "SectionId cannot be blank")
	private Long sectionId;
	
	private Boolean scoreFlag=Boolean.FALSE;

	private UserDetails userDetails;
	
	private Long submissionTypeId;
	
	private String submissionType;

	@NotNull(message = "QuestionResponse cannot be blank")
	private LinkedList<QuestionResponse> questionResponse;
	
	private String offlineDate;
	
	@Transient
	private String snatchbotUserId;
	
	private CommunicationDetails communicationDetails;
	
	private String socialUID;
	
	private String serviceType;
	
	private Long healthWorkerId;
	
	private Boolean unAdisFlag=Boolean.FALSE;
	
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	
	private String surveyStatus;
	
	private Long refIdForMultipleSections;
	
	private String healthWorkerUserName;
	
	private LocationDetails locationDetails;
	
	private String currentAppVersion;
	
	private String countryfromSurvey;
	
	private String name;
	
	private String organizationName;
	
	private String state;
	
	private String lga;
	
	private String hospital;
	
}
