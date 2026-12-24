package com.dure.imonitor.dynamicdashboard.request;

import java.util.List;

import com.dure.imonitor.dynamicdashboard.pojo.FilterCriteria;
import com.dure.imonitor.dynamicdashboard.pojo.HeaderParameters;

import lombok.Data;

@Data
public class ConfigPageRequest {
	
	private String communityId;
	
	private Long componentId;
	
	private String componentName;
	
	private FilterCriteria filterCriteria;
	
	private List<HeaderParameters> headerParameters;
	
}
