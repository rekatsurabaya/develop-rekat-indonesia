package com.dure.imonitor.cases.request;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetDashboardChartInfoUsingCommunityIdWithGlobalFiltersRequest {
	
	private String communityId;
	private Long languageId;
	private GlobalFilters globalFilters;

}
