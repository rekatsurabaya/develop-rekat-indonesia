package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigServiceDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private String communityId;
	private Long serviceId;
	private Long languageId;
	private String serviceName;
	private Integer caseStatusId;
	private String caseStatus;
	private String colour;
	private Boolean isActive;

	public ChartConfigServiceDTO(Long id, Long chartConfigId, String communityId, Long serviceId, Long languageId, String serviceName,
			Integer caseStatusId, String caseStatus, String colour, Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.serviceName = serviceName;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.colour = colour;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
