package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class TemplateSubSectionDTO extends BaseDTO {

	private Long id;
	private String communityId;
	private Long templateSectionId;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private List<Long> serviceIdList;
	private List<Long> surveyIdList;
	private List<Long> surveySectionIdList;
	private Long sequenceId;
	private Boolean isActive;

	public TemplateSubSectionDTO(Long id, String communityId, Long templateSectionId, Long languageId, String name,
			String description, String icon, String contentAlignment, List<Long> serviceIdList, List<Long> surveyIdList,
			List<Long> surveySectionIdList, Long sequenceId, Boolean isActive, Date createdDate, Date lastModifiedDate,
			String createdBy, String lastModifiedBy) {
		this.id = id;
		this.communityId = communityId;
		this.templateSectionId = templateSectionId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.icon = icon;
		this.contentAlignment = contentAlignment;
		this.serviceIdList = serviceIdList;
		this.surveyIdList = surveyIdList;
		this.surveySectionIdList = surveySectionIdList;
		this.sequenceId = sequenceId;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
