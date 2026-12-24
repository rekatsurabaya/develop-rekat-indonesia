package com.dure.imonitor.cases.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class AnalyticCaseSetServiceDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long languageId;
	private Long serviceId;
	private String serviceName;
	private Integer caseStatusId;
	private String caseStatus;
	private Long count;

	public AnalyticCaseSetServiceDTO(Long id, String communityId, Long languageId, Long serviceId,
			String serviceName, Integer caseStatusId, String caseStatus,
			Long count, Date createdDate, Date lastModifiedDate,
			String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.serviceName = serviceName;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.count = count;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

}
