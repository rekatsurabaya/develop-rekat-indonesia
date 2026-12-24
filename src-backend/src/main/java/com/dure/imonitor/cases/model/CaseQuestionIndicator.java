package com.dure.imonitor.cases.model;

import java.util.LinkedHashMap;

import lombok.Data;

@Data
public class CaseQuestionIndicator {
	private Long questionId;
	private String questionName;
	private LinkedHashMap<String,Integer> optionMap;
	private Boolean isActive = Boolean.TRUE;
}
