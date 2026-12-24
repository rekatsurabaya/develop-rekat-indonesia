package com.dure.imonitor.cases.response;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class GetGraphStatsCountUserWiseResponse {
	private Map<String,List<Map<String,Integer>>> count;
}
