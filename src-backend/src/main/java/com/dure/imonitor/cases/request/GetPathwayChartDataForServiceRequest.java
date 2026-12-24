package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.community.pojo.GlobalFilters;

import lombok.Data;

@Data
public class GetPathwayChartDataForServiceRequest {
	private String communityId;
	private List<String> nationalTBIndicators;
	private GlobalFilters globalFilters;
	private Long roleId;
	private Boolean isDefaultFilters = Boolean.TRUE;
}
