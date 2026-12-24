package com.dure.imonitor.rasabot.response;

import lombok.Data;
import net.sf.json.JSONObject;

@Data
public class GetWeeklyUserUsageResponse {
	private JSONObject weeklyUserUsageObject;
}
