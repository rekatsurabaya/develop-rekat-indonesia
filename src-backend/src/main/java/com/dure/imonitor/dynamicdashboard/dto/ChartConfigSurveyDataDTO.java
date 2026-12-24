package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigSurveyDataDTO extends BaseDTO {

	private Long id;
	private Long chartConfigSurveyId;
	private String communityId;
	private Long surveyId;
	private Long languageId;
	private String surveyName;
	private Long submissionTypeId;
	private String submissionType;
	private Long count;
	private Boolean isActive;

	public ChartConfigSurveyDataDTO(Long id, Long chartConfigSurveyId, String communityId, Long surveyId,
			Long languageId, String surveyName, Long submissionTypeId, String submissionType, Long count,
			Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigSurveyId = chartConfigSurveyId;
		this.communityId = communityId;
		this.surveyId = surveyId;
		this.languageId = languageId;
		this.surveyName = surveyName;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.count = count;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
