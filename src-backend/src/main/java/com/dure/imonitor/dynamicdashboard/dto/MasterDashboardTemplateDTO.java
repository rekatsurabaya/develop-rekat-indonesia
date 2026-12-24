package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterDashboardTemplateDTO extends BaseDTO {

	private Long id;
	private Long dashboardTemplateId;
	private Long languageId;
	private String name;
	private String description;
	private String icon;
	private String contentAlignment;
	private Boolean isActive;

	public MasterDashboardTemplateDTO(Long id, Long dashboardTemplateId, Long languageId, String name, String description, String icon,
			String contentAlignment, Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy,
			String lastModifiedBy) {
		this.id = id;
		this.dashboardTemplateId = dashboardTemplateId;
		this.languageId = languageId;
		this.name = name;
		this.description = description;
		this.icon = icon;
		this.contentAlignment = contentAlignment;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
