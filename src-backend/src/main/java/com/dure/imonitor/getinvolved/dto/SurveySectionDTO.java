package com.dure.imonitor.getinvolved.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class SurveySectionDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long sectionId;
	private Long languageId;
	private Long surveyId;
	private String name;
	private String description;
    private Boolean isActive;
    private Long sequenceId;
    private Boolean sectionScoreFlag=Boolean.FALSE;
    
	public SurveySectionDTO(Long id, String communityId, Long sectionId, Long languageId, Long surveyId,String name, String description, Boolean isActive, Long sequenceId,Boolean sectionScoreFlag, Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.sectionId = sectionId;
		this.languageId = languageId;
		this.surveyId = surveyId;
		this.name = name;
		this.description = description;
		this.isActive = isActive;
		this.sequenceId = sequenceId;
		this.sectionScoreFlag=sectionScoreFlag;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
		
	}
	
	
}
