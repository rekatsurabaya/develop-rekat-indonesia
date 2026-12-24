package com.dure.imonitor.getinvolved.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ServiceSectionDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long languageId;
	private Long serviceId;
	private Long sectionId;
	private String name;
	private String description;
    private Boolean isActive;
    private Boolean attachmentFlag;
    private Boolean sectionNameVisible;
    
	public ServiceSectionDTO(Long id, String communityId, Long languageId, Long serviceId,Long sectionId,String name, String description, Boolean isActive, Boolean attachmentFlag,
			Boolean sectionNameVisible,Date createdDate,
			Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.languageId = languageId;
		this.serviceId = serviceId;
		this.sectionId = sectionId;
		this.name = name;
		this.description = description;
		this.isActive = isActive;
		this.attachmentFlag = attachmentFlag;
		this.sectionNameVisible = sectionNameVisible;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
	
}