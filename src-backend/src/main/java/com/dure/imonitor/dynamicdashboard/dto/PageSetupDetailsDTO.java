package com.dure.imonitor.dynamicdashboard.dto;

import java.util.List;

import com.dure.imonitor.core.dto.BaseDTO;
import com.dure.imonitor.dynamicdashboard.pojo.FilterCriteria;
import com.dure.imonitor.dynamicdashboard.pojo.HeaderParameters;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PageSetupDetailsDTO extends BaseDTO{

	private Long id;
	
	private String communityId;
	
	private Long componentId;
	
	private String componentName;
	
	private FilterCriteria filterCriteria;
	
	private List<HeaderParameters> headerParameters;
	
	private Boolean isActive;
	
	public PageSetupDetailsDTO() {
		
	}
}
