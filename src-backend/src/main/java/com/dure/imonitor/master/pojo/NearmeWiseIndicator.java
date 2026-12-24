package com.dure.imonitor.master.pojo;

import java.util.Map;

import lombok.Data;
@Data
public class NearmeWiseIndicator {

	private String nearmeName;
	
	private Long surveySubmiitedCount;
	
	private Map<String, Map<String,Integer>> indicatorCountFacilityWise;
}
