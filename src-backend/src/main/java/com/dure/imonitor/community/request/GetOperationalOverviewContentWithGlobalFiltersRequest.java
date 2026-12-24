package com.dure.imonitor.community.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetOperationalOverviewContentWithGlobalFiltersRequest {
	
	private String communityId;
	private Integer languageId;
	private GlobalFilters globalFilters;

}
