package com.dure.imonitor.dynamicdashboard.dto;

import java.util.Date;
import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class MasterChartDTO extends BaseDTO {

	private Long id;
	private String name;
	private Boolean isdualaxis;
	private List<String> axisDetails;
	private Boolean isActive;

	public MasterChartDTO(Long id, String name, Boolean isdualaxis, List<String> axisDetails, Boolean isActive,
			Date createdDate, Date lastModifiedDate, String createdBy, String lastModifiedBy) {
		this.id = id;
		this.name = name;
		this.isdualaxis = isdualaxis;
		this.axisDetails = axisDetails;
		this.isActive = isActive;
		this.createdDate = createdDate;
		this.lastModifiedDate = lastModifiedDate;
		this.createdBy = createdBy;
		this.lastModifiedBy = lastModifiedBy;
	}
}
