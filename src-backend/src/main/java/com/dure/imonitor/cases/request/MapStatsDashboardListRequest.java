package com.dure.imonitor.cases.request;

import lombok.Data;

@Data
public class MapStatsDashboardListRequest {
	String communityId;
	Long serviceId;
	Long questionId;
	
}
