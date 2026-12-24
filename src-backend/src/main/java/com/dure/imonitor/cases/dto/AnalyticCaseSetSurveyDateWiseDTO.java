package com.dure.imonitor.cases.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AnalyticCaseSetSurveyDateWiseDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long languageId;
	private Long submissionTypeId;
	private String submissionType;
	private Long totalCount;

	public AnalyticCaseSetSurveyDateWiseDTO(Long id, String communityId, Long languageId, Long submissionTypeId,
			String submissionType, Long totalCount, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.submissionTypeId = submissionTypeId;
		this.submissionType = submissionType;
		this.totalCount = totalCount;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}

}
