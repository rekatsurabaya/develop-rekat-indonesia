package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class ChartConfigAxisDetailsDTO extends BaseDTO {

	private Long id;
	private Long chartConfigId;
	private String name;
	private String label;
	private String colour;
	private Boolean isActive;

	public ChartConfigAxisDetailsDTO(Long id, Long chartConfigId, String name, String label, String colour,
			Boolean isActive, Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.chartConfigId = chartConfigId;
		this.name = name;
		this.label = label;
		this.colour = colour;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
