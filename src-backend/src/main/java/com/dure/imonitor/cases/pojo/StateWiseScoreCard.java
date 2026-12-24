package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class StateWiseScoreCard {

	private String district; 
	Map<String, Map<String,Integer>> indicatorCountDistrictWise;
}
