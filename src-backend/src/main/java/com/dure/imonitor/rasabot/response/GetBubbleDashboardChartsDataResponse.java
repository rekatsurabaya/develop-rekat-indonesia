package com.dure.imonitor.rasabot.response;

import java.util.HashMap;

import lombok.Data;

@Data
public class GetBubbleDashboardChartsDataResponse {

	private HashMap<String, HashMap<String,Integer>> categoryWiseResponseData;
}
