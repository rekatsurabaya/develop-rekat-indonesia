package com.dure.imonitor.cases.dto;

import java.util.Date;
import java.util.LinkedList;
import java.util.List;

import com.dure.imonitor.cases.pojo.QuestionResponse;
import com.dure.imonitor.cases.pojo.UserDetails;
import com.dure.imonitor.core.constants.Constants;
import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.user.pojo.LocationDetails;
import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CaseSetSurveyDTO extends BaseDTO {

	private Long id;
	private Long sectionRefId;  // added for multiple sections 
	private String communityId;
	private Long languageId;
	private Long userId;
	private String socialUID;
	private Long surveyId;
	private String surveyName;
	
	private Long sectionId;
	private Long submissionTypeId;
	private String submissionType;
	private UserDetails userDetails;
	private List<QuestionResponse> questionResponse;
	@JsonFormat(pattern = Constants.DATE_FORMAT)
	private Date offlineDate;
	private String snatchbotUserId;
	private String channelType;
	
	private LinkedList<Long> sectionIds;
	private List<LinkedList<QuestionResponse>> questionResponses;
	private Long healthWorkerId;
	private LocationDetails locationDetails;
	private String surveyStatus;
	private LinkedList<Long> surveyPrimaryIds = new LinkedList<Long>();
	private String healthWorkerUserName;
	
	
	public CaseSetSurveyDTO(Long id, String communityId, Long languageId, Long userId, Long surveyId, String surveyName,
			Long sectionId, Long submissionTypeId, String submissionType, UserDetails userDetails,
			List<QuestionResponse> questionResponse, Date offlineDate,String snatchbotUserId,LinkedList<Long> sectionIds,List<LinkedList<QuestionResponse>> questionResponses,Long healthWorkerId,LocationDetails locationDetails,Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {

		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.userId = userId;
		this.surveyId = surveyId;
		this.surveyName = surveyName;
		this.sectionId = sectionId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.userDetails = userDetails;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
		this.snatchbotUserId = snatchbotUserId;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.healthWorkerId = healthWorkerId;
		this.locationDetails = locationDetails;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		
	}
	public CaseSetSurveyDTO(Long id, String communityId, Long languageId, Long userId, Long surveyId, String surveyName,
			Long sectionId, Long submissionTypeId, String submissionType, UserDetails userDetails,
			List<QuestionResponse> questionResponse, Date offlineDate,String snatchbotUserId, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy,String channelType,LinkedList<Long> sectionIds,List<LinkedList<QuestionResponse>> questionResponses,Long healthWorkerId,LocationDetails locationDetails) {

		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.userId = userId;
		this.surveyId = surveyId;
		this.surveyName = surveyName;
		this.sectionId = sectionId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.userDetails = userDetails;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
		this.snatchbotUserId = snatchbotUserId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.channelType = channelType;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.healthWorkerId = healthWorkerId;
		this.locationDetails = locationDetails;
		
		
	}
	public CaseSetSurveyDTO(Long id, String communityId, Long languageId, Long userId, Long surveyId, String surveyName,
			Long sectionId, Long submissionTypeId, String submissionType, UserDetails userDetails,
			List<QuestionResponse> questionResponse, Date offlineDate,String snatchbotUserId, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy,String channelType,LinkedList<Long> sectionIds,List<LinkedList<QuestionResponse>> questionResponses,Long healthWorkerId,Long sectionRefId,LocationDetails locationDetails,String surveyStatus,
			LinkedList<Long> surveyPrimaryIds) {

		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.userId = userId;
		this.surveyId = surveyId;
		this.surveyName = surveyName;
		this.sectionId = sectionId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.userDetails = userDetails;
		this.questionResponse = questionResponse;
		this.offlineDate = offlineDate;
		this.snatchbotUserId = snatchbotUserId;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		this.channelType = channelType;
		this.sectionIds = sectionIds;
		this.questionResponses = questionResponses;
		this.healthWorkerId = healthWorkerId;
		this.sectionRefId=sectionRefId; 
		this.locationDetails = locationDetails;
		this.surveyStatus=surveyStatus;
		this.surveyPrimaryIds = surveyPrimaryIds;
		
		
	}
//	public CaseSetSurveyDTO(Long id, Long sectionRefId, String communityId, Long languageId, Long userId,
//			String socialUID, Long surveyId, String surveyName, Long sectionId, Long submissionTypeId,
//			String submissionType, UserDetails userDetails, List<QuestionResponse> questionResponse, Date offlineDate,
//			String snatchbotUserId, String channelType, LinkedList<Long> sectionIds,
//			List<LinkedList<QuestionResponse>> questionResponses, Long healthWorkerId, LocationDetails locationDetails,
//			String surveyStatus, LinkedList<Long> surveyPrimaryIds, String healthWorkerUserName) {
//		super();
//		this.id = id;
//		this.sectionRefId = sectionRefId;
//		this.communityId = communityId;
//		this.languageId = languageId;
//		this.userId = userId;
//		this.socialUID = socialUID;
//		this.surveyId = surveyId;
//		this.surveyName = surveyName;
//		this.sectionId = sectionId;
//		this.submissionTypeId = submissionTypeId;
//		this.submissionType = submissionType;
//		this.userDetails = userDetails;
//		this.questionResponse = questionResponse;
//		this.offlineDate = offlineDate;
//		this.snatchbotUserId = snatchbotUserId;
//		this.channelType = channelType;
//		this.sectionIds = sectionIds;
//		this.questionResponses = questionResponses;
//		this.healthWorkerId = healthWorkerId;
//		this.locationDetails = locationDetails;
//		this.surveyStatus = surveyStatus;
//		this.surveyPrimaryIds = surveyPrimaryIds;
//		this.healthWorkerUserName = healthWorkerUserName;
//	}
	
	public CaseSetSurveyDTO(Long id, String communityId, Long languageId, Long userId, Long surveyId, String surveyName,
	        Long sectionId, Long submissionTypeId, String submissionType, UserDetails userDetails,
	        List<QuestionResponse> questionResponse, Date offlineDate, String snatchbotUserId,
	        Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy,
	        String channelType, LinkedList<Long> sectionIds, List<LinkedList<QuestionResponse>> questionResponses,
	        Long healthWorkerId, Long sectionRefId, LocationDetails locationDetails, String surveyStatus,
	        LinkedList<Long> surveyPrimaryIds, String healthWorkerUserName) {

	    this.id = id;
	    this.communityId = communityId;
	    this.languageId = languageId;
	    this.userId = userId;
	    this.surveyId = surveyId;
	    this.surveyName = surveyName;
	    this.sectionId = sectionId;
	    this.submissionTypeId = submissionTypeId;
	    this.submissionType = submissionType;
	    this.userDetails = userDetails;
	    this.questionResponse = questionResponse;
	    this.offlineDate = offlineDate;
	    this.snatchbotUserId = snatchbotUserId;
	    this.createdDate = createdDate;
	    this.lastModifiedDate = lastModifiedDate;
	    this.createdBy = createdBy;
	    this.lastModifiedBy = lastModifiedBy;
	    this.channelType = channelType;
	    this.sectionIds = sectionIds;
	    this.questionResponses = questionResponses;
	    this.healthWorkerId = healthWorkerId;
	    this.sectionRefId = sectionRefId;
	    this.locationDetails = locationDetails;
	    this.surveyStatus = surveyStatus;
	    this.surveyPrimaryIds = surveyPrimaryIds;
	    this.healthWorkerUserName = healthWorkerUserName;
	}

	
}
