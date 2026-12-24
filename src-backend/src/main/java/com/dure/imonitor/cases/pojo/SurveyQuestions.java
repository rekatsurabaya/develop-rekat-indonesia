package com.dure.imonitor.cases.pojo;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class SurveyQuestions {
	private Long questionId;
	private String questionName;
	private Map<String,String> optionMap;
	private List<String> response;
	private List<String> imageTags;
}
