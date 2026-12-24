package com.dure.imonitor.cases.request;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class UpdateAnalyticsDataAsPerStatusRequest {
	private String communityId;
	private JSONArray responseArray;
}
