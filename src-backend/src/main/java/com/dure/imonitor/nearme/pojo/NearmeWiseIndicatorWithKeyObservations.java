package com.dure.imonitor.nearme.pojo;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class NearmeWiseIndicatorWithKeyObservations {
	
	private String nearmeName;
	
	private Long surveySubmiitedCount;
	
	private Map<String, Map<String,Integer>> indicatorCountFacilityWise;
	
	private List<String> keyObservations;
	
	private String district;
	
	private String facilityType;
}
