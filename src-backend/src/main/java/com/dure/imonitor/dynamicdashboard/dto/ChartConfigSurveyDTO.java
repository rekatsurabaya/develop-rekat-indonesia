package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigSurveyDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private String communityId;
	private Long surveyId;
	private Long languageId;
	private String surveyName;
	private Long submissionTypeId;
	private String submissionType;
	private String colour;
	private Boolean isActive;

	public ChartConfigSurveyDTO(Long id, Long chartConfigId, String communityId, Long surveyId, Long languageId,
			String surveyName, Long submissionTypeId, String submissionType, String colour, Boolean isActive, Date createdDate, Date lastModifiedDate,
			String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.communityId = communityId;
		this.surveyId = surveyId;
		this.languageId = languageId;
		this.surveyName = surveyName;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.colour = colour;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
