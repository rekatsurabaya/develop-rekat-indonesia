package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigCommunityDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private String communityId;
	private Long languageId;
	private Long componentId;
	private Integer caseStatusId;
	private String caseStatus;
	private Long submissionTypeId;
	private String submissionType;
	private String colour;
	private Boolean isActive;

	public ChartConfigCommunityDTO(Long id, Long chartConfigId, String communityId, Long languageId, Long componentId,
			Integer caseStatusId, String caseStatus, Long submissionTypeId, String submissionType, String colour, Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.communityId = communityId;
		this.languageId = languageId;
		this.componentId = componentId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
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
