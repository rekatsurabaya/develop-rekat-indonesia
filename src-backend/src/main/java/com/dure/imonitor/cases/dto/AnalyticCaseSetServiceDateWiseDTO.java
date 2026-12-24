package com.dure.imonitor.cases.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticCaseSetServiceDateWiseDTO extends BaseDTO {

	private static final long serialVersionUID = 1L;
	private Long id;
	private String communityId;
	private Long languageId;
	private Integer caseStatusId;
	private String caseStatus;
	private Long totalCount;
	
	public AnalyticCaseSetServiceDateWiseDTO(Long id, String communityId, Long languageId, Integer caseStatusId, String caseStatus,
			Long totalCount, Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.totalCount = totalCount;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

}
