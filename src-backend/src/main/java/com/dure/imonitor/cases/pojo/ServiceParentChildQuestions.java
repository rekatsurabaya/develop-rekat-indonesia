package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;

@Data
public class ServiceParentChildQuestions {
	private Long questionId;
	private String questionName;
	private Integer countData;
	private Map<String,Long> optionLabelCount;
	}
