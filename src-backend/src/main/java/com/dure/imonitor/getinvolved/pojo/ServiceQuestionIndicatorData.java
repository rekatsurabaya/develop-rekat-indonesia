package com.dure.imonitor.getinvolved.pojo;

import java.util.LinkedHashMap;

import lombok.Data;

@Data
public class ServiceQuestionIndicatorData {
	private Long questionId;
	private LinkedHashMap<String,Integer> optionMap;
	private Boolean isActive = Boolean.TRUE;
}
