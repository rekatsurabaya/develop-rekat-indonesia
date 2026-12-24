package com.dure.imonitor.rasabot.request;

import lombok.Data;

@Data
public class GetDashboardChartsDataRequest {
	private String communityId;
	private String channel;
}
