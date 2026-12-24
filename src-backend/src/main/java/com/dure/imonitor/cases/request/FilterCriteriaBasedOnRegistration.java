package com.dure.imonitor.cases.request;

import java.util.List;

import lombok.Data;

@Data
public class FilterCriteriaBasedOnRegistration {

	private Integer questionId;
	private String questionName;
	private String name;
	private List<Integer> options;
	private List<Object> responseOptions;

}

