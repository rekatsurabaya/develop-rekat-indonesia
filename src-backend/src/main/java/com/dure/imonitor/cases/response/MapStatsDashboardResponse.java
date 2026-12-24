package com.dure.imonitor.cases.response;

import java.util.ArrayList;
import java.util.List;

import lombok.Data;

@Data
public class MapStatsDashboardResponse {

	private String communityId;
	private Long serviceId;
	private Long questionId;
	private List<RegionMapStatsDashboardResponse> regionResponses = new ArrayList<RegionMapStatsDashboardResponse>();
	
}
