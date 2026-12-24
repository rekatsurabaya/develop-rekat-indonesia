package com.dure.imonitor.cases.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatusDetails;
import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class WorkflowCommunityCaseStatusDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Integer caseStatusId;
	private String caseStatus;
	List<CaseStatusDetails> caseStatusList;

	public WorkflowCommunityCaseStatusDTO(Long id, String communityId, Integer caseStatusId, String caseStatus,
			List<CaseStatusDetails> caseStatusList, Date createdDate, Date lastModifiedDate,
			String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.caseStatusId = caseStatusId;
		this.caseStatus = caseStatus;
		this.caseStatusList = caseStatusList;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

}
