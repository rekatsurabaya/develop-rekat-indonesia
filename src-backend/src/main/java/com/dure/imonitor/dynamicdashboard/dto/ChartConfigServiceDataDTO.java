package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigServiceDataDTO extends BaseDTO {

	private Long id;
	private Long chartConfigServiceId;
	private String communityId;
	private Long serviceId;
	private Long languageId;
	private String serviceName;
	private Integer caseStatusId;
	private String caseStatus;
	private Long count;
	private Boolean isActive;

	public ChartConfigServiceDataDTO(Long id, Long chartConfigServiceId, String communityId, Long serviceId, Long languageId,
			String serviceName, Integer caseStatusId, String caseStatus, Long count, Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.chartConfigServiceId = chartConfigServiceId;
		this.communityId = communityId;
		this.serviceId = serviceId;
		this.languageId = languageId;
		this.serviceName = serviceName;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.count = count;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
