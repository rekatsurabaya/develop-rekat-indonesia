package com.dure.imonitor.cases.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.cases.pojo.SurveyQuestions;
import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.model.UserAggregatedData;
import com.dure.imonitor.user.pojo.LocationDetails;

import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
@Document(collection = "surveyAggregatedData")
public class SurveyAggregatedData extends BaseDocument {
	@Transient
    public static final String SEQUENCE_NAME = "survey_aggregated_data_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	@NotNull
	private String communityId;
	
	private Long surveyCaseId;
	
	private Long surveyId;
	
	private Long sectionId;
	
	private UserAggregatedData userAggregatedData;
	
	private List<SurveyQuestions> surveyQuestionsList;
	
	private String channel;
	
	private Boolean isActive = Boolean.TRUE;
	
	private Date caseRaisedDate;
	
	private Date caseModifiedDate;
	
	private LocationDetails locationDetails;
	
	private Long healthWorkerId;
	
	private String surveyStatus;
	
	private String socialUID;
	
	private Long userId;

	/** Copied from source caseset_survey at aggregation write time */
	private List<Long> projectIds;

	public SurveyAggregatedData(Long id, @NotNull String communityId,Long surveyCaseId,Long surveyId,Long sectionId, UserAggregatedData userAggregatedData,
			List<SurveyQuestions> surveyQuestionsList, String channel, Boolean isActive, Date caseRaisedDate, Date caseModifiedDate,LocationDetails locationDetails,
			Date createdDate,Date lastModifiedDate,Long healthWorkerId,String surveyStatus,String socailUID,Long userId) {
		this.id = id;
		this.communityId = communityId;
		this.surveyCaseId = surveyCaseId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.userAggregatedData = userAggregatedData;
		this.surveyQuestionsList = surveyQuestionsList;
		this.channel = channel;
		this.isActive = isActive;
		this.caseRaisedDate = caseRaisedDate;
		this.caseModifiedDate = caseModifiedDate;
		this.locationDetails = locationDetails;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.healthWorkerId = healthWorkerId;
		this.surveyStatus = surveyStatus;
		this.socialUID=socailUID;
		this.userId=userId;
	}
	
	public SurveyAggregatedData(Long id, @NotNull String communityId,Long surveyCaseId,Long surveyId,Long sectionId, UserAggregatedData userAggregatedData,
			List<SurveyQuestions> surveyQuestionsList, String channel, Boolean isActive, Date caseRaisedDate, Date caseModifiedDate,LocationDetails locationDetails,
			Date createdDate,Date lastModifiedDate,Long healthWorkerId,String surveyStatus) {
		this.id = id;
		this.communityId = communityId;
		this.surveyCaseId = surveyCaseId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.userAggregatedData = userAggregatedData;
		this.surveyQuestionsList = surveyQuestionsList;
		this.channel = channel;
		this.isActive = isActive;
		this.caseRaisedDate = caseRaisedDate;
		this.caseModifiedDate = caseModifiedDate;
		this.locationDetails = locationDetails;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.healthWorkerId = healthWorkerId;
		this.surveyStatus = surveyStatus;
	}
	
	public SurveyAggregatedData() {
		
	}
	
	
}
