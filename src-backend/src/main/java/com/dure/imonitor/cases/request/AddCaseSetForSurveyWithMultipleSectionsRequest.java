package com.dure.imonitor.cases.request;

import java.util.LinkedList;
import java.util.List;

import org.springframework.data.annotation.Transient;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AddCaseSetForSurveyWithMultipleSectionsRequest {

	@NotNull(message = "CommunityId cannot be blank")
	private String communityId;

	@NotNull(message = "LanguageId cannot be blank")
	private Long languageId;

	@NotNull(message = "UserId cannot be blank")
	private Long userId;

	@NotNull(message = "SurveyId cannot be blank")
	private Long surveyId;

	@NotNull(message = "SectionId cannot be blank")
	private LinkedList<Long> sectionId;

	private UserDetails userDetails;
	
	private Long submissionTypeId;
	
	private String submissionType;

	@NotNull(message = "QuestionResponse cannot be blank")
	private List<LinkedList<QuestionResponse>> questionResponse;
	
	private String offlineDate;
	
	@Transient
	private String snatchbotUserId;
	
	private CommunicationDetails communicationDetails;
	
	private String socialUID;
	
	private String serviceType;
	
	private Long healthWorkerId;
	
	private Long healthWorkerUserName;
	
	
	
}

