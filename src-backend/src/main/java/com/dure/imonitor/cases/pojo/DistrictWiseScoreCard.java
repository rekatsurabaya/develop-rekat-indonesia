package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class DistrictWiseScoreCard {

	private String facilityType;
	Map<String, Map<String,Integer>> indicatorCountFacilityTypeWise;
}
