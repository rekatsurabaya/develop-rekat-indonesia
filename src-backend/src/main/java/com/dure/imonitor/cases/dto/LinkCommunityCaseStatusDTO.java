package com.dure.imonitor.cases.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class LinkCommunityCaseStatusDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Integer caseStatusId;
	private String caseStatus;

	public LinkCommunityCaseStatusDTO(Long id, String communityId, Integer caseStatusId, String caseStatus,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

}
