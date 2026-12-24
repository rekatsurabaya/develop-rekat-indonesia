package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigServiceDependentQuestionDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private Long serviceId;
	private Long languageId;
	private Long questionId;
	private Long dependentQuestionId;
	private String dependentQuestionName;
	private String optionSelectedId;
	private String optionSelectedName;
	private String colour;
	private Boolean isActive;

	public ChartConfigServiceDependentQuestionDTO(Long id, Long chartConfigId, Long serviceId, Long languageId,
			Long questionId, Long dependentQuestionId, String dependentQuestionName, String optionSelectedId,
			String optionSelectedName, String colour, Boolean isActive, Date createdDate, Date lastModifiedDate,
			String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.questionId = questionId;
		this.dependentQuestionId = dependentQuestionId;
		this.dependentQuestionName = dependentQuestionName;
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
