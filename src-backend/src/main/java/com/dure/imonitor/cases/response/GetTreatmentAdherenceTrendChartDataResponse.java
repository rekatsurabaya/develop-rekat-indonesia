package com.dure.imonitor.cases.response;

import java.util.Map;

import lombok.Data;

@Data
public class GetTreatmentAdherenceTrendChartDataResponse {
	
	private Map<String,Map<String,Integer>> response;

}
