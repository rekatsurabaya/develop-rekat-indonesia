package com.dure.imonitor.rasabot.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class GetMontlyModuleWiseUsageDataResponse {
	private Map<String,Integer> monthlyModuleWiseUsage;
	private Map<String,List<Map<String, Integer>>> monthlyModuleWiseChitCatUsage;
}
