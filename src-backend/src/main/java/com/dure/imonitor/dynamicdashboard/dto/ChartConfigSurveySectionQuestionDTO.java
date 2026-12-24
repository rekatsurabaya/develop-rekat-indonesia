package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigSurveySectionQuestionDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private Long surveyId;
	private Long sectionId;
	private Long languageId;
	private Long questionId;
	private String questionName;
	private String optionSelectedId;
	private String optionSelectedName;
	private String colour;
	private Boolean isActive;

	public ChartConfigSurveySectionQuestionDTO(Long id, Long chartConfigId, Long surveyId, Long sectionId, Long languageId, Long questionId,
			String questionName, String optionSelectedId, String optionSelectedName, String colour, Boolean isActive,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.surveyId = surveyId;
		this.sectionId = sectionId;
		this.languageId = languageId;
		this.questionId = questionId;
		this.questionName = questionName;
		this.optionSelectedId = optionSelectedId;
		this.optionSelectedName = optionSelectedName;
		this.colour = colour;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
