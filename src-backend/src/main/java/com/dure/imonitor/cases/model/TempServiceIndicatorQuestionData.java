package com.dure.imonitor.cases.model;

import java.util.LinkedHashMap;
import java.util.Map;

import lombok.Data;

@Data
public class TempServiceIndicatorQuestionData {
	private Long questionId;
	private Long languageId;
	private String questionName;
	private Long subQuestionId;
	private LinkedHashMap<String,Integer> optionMap;
	private Map<String,String> optionLabelMap;
	private Boolean isActive = Boolean.TRUE;
}
