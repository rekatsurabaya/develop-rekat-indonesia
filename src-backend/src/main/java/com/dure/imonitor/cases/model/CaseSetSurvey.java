package com.dure.imonitor.cases.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.dto.CaseSetSurveyDTO;
import com.dure.imonitor.cases.pojo.CaseStatus;
import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.nearme.service.pojo.NearmeCaseIdDetails;
import com.dure.imonitor.user.pojo.CommunicationDetails;
import com.dure.imonitor.user.pojo.LocationDetails;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Document(collection = "caseset_survey")
public class CaseSetSurvey extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "caseset_survey_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	
	@Indexed
	private Long sectionRefId;   // added for multiple sections 
	

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	@Indexed
	private Long languageId;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private Long userId;
	
	private String socialUID;
	@Indexed
	private Long surveyId;

	private String surveyName;

	@Indexed
	private Long sectionId;

	private Long submissionTypeId;

	private String submissionType;

	private UserDetails userDetails;

	private LinkedList<QuestionResponse> questionResponse;

	private Date offlineDate;

	private String snatchbotUserId;

	private Boolean isActive = Boolean.TRUE;

	private CommunicationDetails communicationDetails = new CommunicationDetails();
	private String startTime;
	private String surveyFrom;
	private String endTime;
	private int questionIndex;
	private String serviceType;
	private String fromNumber;
	private Boolean isAboutToFinish = Boolean.FALSE;
	private String surveyStatus;
	private String managingStatus = "Open";
	
	private LinkedList<Long> sectionIds = new LinkedList<Long>();
	private List<LinkedList<QuestionResponse>> questionResponses = new ArrayList<LinkedList<QuestionResponse>>();
	private Long healthWorkerId;
	private Boolean isEditted;
	private LocationDetails locationDetails;
	private NearmeCaseIdDetails nearmeCaseIdDetails;
	private String userName;
	private LinkedList<Long> surveyPrimaryIds = new LinkedList<Long>();
	private String healthWorkerUserName;
	private String currentAppVersion;
	private String countryfromSurvey;
	private String name;
	private String organizationName;
	private String state;
	private String lga;
	private String hospital;
	private CaseStatus caseStatus;
	
	private List<CaseStatus> caseHistory;

	/** Immutable Project IDs matched at submission / migration time */
	private List<Long> projectIds;
	
	
	public CaseSetSurvey(Long id, Long sectionRefId, @NotBlank @Size(max = 20) String communityId, Long languageId,
			@NotBlank @Size(max = 20) Long userId, String socialUID, Long surveyId, String surveyName, Long sectionId,
			Long submissionTypeId, String submissionType, UserDetails userDetails,
			LinkedList<QuestionResponse> questionResponse, Date offlineDate, String snatchbotUserId, Boolean isActive,
			CommunicationDetails communicationDetails, String startTime, String surveyFrom, String endTime,
			int questionIndex, String serviceType, String fromNumber, Boolean isAboutToFinish, String surveyStatus,
			String managingStatus, LinkedList<Long> sectionIds, List<LinkedList<QuestionResponse>> questionResponses,
			Long healthWorkerId,String healthWorkerUserName ,String name, String organizationName) {
		super();
		this.id = id;
		this.sectionRefId = sectionRefId;
		this.communityId = communityId;
		this.languageId = languageId;
		this.userId = userId;
		this.socialUID = socialUID;
		this.surveyId = surveyId;
		this.surveyName = surveyName;
		this.sectionId = sectionId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.userDetails = userDetails;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
		this.snatchbotUserId = snatchbotUserId;
		this.isActive = isActive;
		this.communicationDetails = communicationDetails;
		this.startTime = startTime;
		this.surveyFrom = surveyFrom;
		this.endTime = endTime;
		this.questionIndex = questionIndex;
		this.serviceType = serviceType;
		this.fromNumber = fromNumber;
		this.isAboutToFinish = isAboutToFinish;
		this.surveyStatus = surveyStatus;
		this.managingStatus = managingStatus;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUserName = healthWorkerUserName;
	    this.name = name;                       
	    this.organizationName = organizationName;
	    		
	}
	
	public CaseSetSurvey(Long id, Long sectionRefId, @NotBlank @Size(max = 20) String communityId, Long languageId,
			@NotBlank @Size(max = 20) Long userId, String socialUID, Long surveyId, String surveyName, Long sectionId,
			Long submissionTypeId, String submissionType, UserDetails userDetails,
			LinkedList<QuestionResponse> questionResponse, Date offlineDate, String snatchbotUserId, Boolean isActive,
			CommunicationDetails communicationDetails, String startTime, String surveyFrom, String endTime,
			int questionIndex, String serviceType, String fromNumber, Boolean isAboutToFinish, String surveyStatus,
			String managingStatus, LinkedList<Long> sectionIds, List<LinkedList<QuestionResponse>> questionResponses,
			Long healthWorkerId,String healthWorkerUserName ,String name, String organizationName,  String state, String lga, String hospital) {
		super();
		this.id = id;
		this.sectionRefId = sectionRefId;
		this.communityId = communityId;
		this.languageId = languageId;
		this.userId = userId;
		this.socialUID = socialUID;
		this.surveyId = surveyId;
		this.surveyName = surveyName;
		this.sectionId = sectionId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.userDetails = userDetails;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
		this.snatchbotUserId = snatchbotUserId;
		this.isActive = isActive;
		this.communicationDetails = communicationDetails;
		this.startTime = startTime;
		this.surveyFrom = surveyFrom;
		this.endTime = endTime;
		this.questionIndex = questionIndex;
		this.serviceType = serviceType;
		this.fromNumber = fromNumber;
		this.isAboutToFinish = isAboutToFinish;
		this.surveyStatus = surveyStatus;
		this.managingStatus = managingStatus;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.healthWorkerId = healthWorkerId;
		this.healthWorkerUserName = healthWorkerUserName;
	    this.name = name;                       
	    this.organizationName = organizationName;
	    this.state = state;
	    this.lga = lga;
	    this.hospital = hospital;
	    		
	}
	
	public CaseSetSurveyDTO getCaseSetSurveyDTO() {
		return new CaseSetSurveyDTO(id, communityId, languageId, userId, surveyId, surveyName, sectionId,
				submissionTypeId, submissionType, userDetails, questionResponse, offlineDate, snatchbotUserId,
				createdDate, lastModifiedDate, createdBy, lastModifiedBy, communicationDetails!=null?communicationDetails.getChannel():null,sectionIds != null ? sectionIds : null,questionResponses != null ? questionResponses : null
						,healthWorkerId,sectionRefId,locationDetails,surveyStatus,surveyPrimaryIds != null ? surveyPrimaryIds : null,healthWorkerUserName);
	}
	

	public QuestionResponse getQuestionByNumber(int number) {
		return isValidQuestionNumber(number) ? questionResponse.get(number - 1) : null;
	}

	public boolean isValidQuestionNumber(int number) {
		return number > 0 && number <= questionResponse.size();
	}

	public boolean isLastQuestion(QuestionResponse currentQuestion) {
		int nextNumber = getNextQuestionNumber(currentQuestion);
		return !isValidQuestionNumber(nextNumber);
	}

	public int getNextQuestionNumber(QuestionResponse currentQuestion) {
		return questionResponse.indexOf(currentQuestion) + 2;
	}

	public CaseSetSurvey() {
		super();
	}

	public CaseSetSurvey(long sequence, Object sectionRefId2, String communityId2, Long languageId2, Long userId2,
			String socialUID2, Long surveyId2, String name, Object sectionId2, Long submissionTypeId2,
			String submissionType2, UserDetails userDetails2, Object questionResponse2, Date offlineDate2,
			String snatchbotUserId2, boolean isActive2, Object communicationDetails2, Object startTime2,
			Object surveyFrom2, Object endTime2, int questionIndex2, Object serviceType2, Object fromNumber2,
			boolean isAboutToFinish2, Object surveyStatus2, Object managingStatus2, LinkedList<Long> sectionId3,
			List<LinkedList<QuestionResponse>> questionResponse3, Long healthWorkerId2, Long long1) {
		
	}

}