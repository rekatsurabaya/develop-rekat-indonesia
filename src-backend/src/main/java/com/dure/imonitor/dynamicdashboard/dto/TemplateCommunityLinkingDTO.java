package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class TemplateCommunityLinkingDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long templateId;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private Long sequenceId;
	private Boolean isActive;

	public TemplateCommunityLinkingDTO(Long id, String communityId, Long templateId, Long languageId, String name,
			String description, String icon, String contentAlignment, Long sequenceId, Boolean isActive,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.templateId = templateId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.icon = icon;
		this.contentAlignment = contentAlignment;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
