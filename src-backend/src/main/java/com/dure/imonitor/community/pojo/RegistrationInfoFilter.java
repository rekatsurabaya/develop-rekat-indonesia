package com.dure.imonitor.community.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class RegistrationInfoFilter {
	
	private Integer questionId;
	
	private String option;
	
	private Long languageId;
	
	private Map<String,Long> additionalParam;

}
