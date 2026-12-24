package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigServiceQuestionDataDTO extends BaseDTO {

	private Long id;
	private Long chartConfigQuestionId;
	private Long serviceId;
	private Long languageId;
	private Long questionId;
	private String optionSelectedId;
	private String optionSelectedName;
	private Long count;
	private Boolean isActive;

	public ChartConfigServiceQuestionDataDTO(Long id, Long chartConfigQuestionId, Long serviceId, Long languageId, Long questionId,
			String optionSelectedId, String optionSelectedName, Long count, Boolean isActive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigQuestionId = chartConfigQuestionId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.questionId = questionId;
		this.optionSelectedId = optionSelectedId;
		this.optionSelectedName = optionSelectedName;
		this.count = count;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
