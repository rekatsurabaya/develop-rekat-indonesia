package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class UnAidsSurveyIndicator {

	private String questionName;
	
	private Map<String,Long> optionWiseCount;
	private Integer denominator;
	private Integer numerator;
}
