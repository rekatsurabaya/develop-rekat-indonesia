package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long templateSectionId;
	private Long templateSubSectionId;
	private Long languageId;
	private Long chartId;
	private Long operationsId;
	private Long componentId;
	private String name;
	private String description;
	private Long sequenceId;
	private Boolean isActive;

	public ChartConfigDTO(Long id, String communityId, Long templateSectionId, Long templateSubSectionId, Long languageId, Long chartId,
			Long operationsId, Long componentId, String name, String description, Long sequenceId, Boolean isActive, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.templateSectionId = templateSectionId;
		this.templateSubSectionId = templateSubSectionId;
		this.languageId = languageId;
		this.chartId = chartId;
		this.operationsId = operationsId;
		this.componentId = componentId;
		this.name = name;
		this.description = description;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
