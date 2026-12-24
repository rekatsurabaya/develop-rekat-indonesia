package com.dure.imonitor.cases.pojo;

import java.util.Map;

import lombok.Data;
import net.sf.json.JSONArray;

@Data
public class ServiceParentChildQuestionData {
	private Long questionId;
	private String questionName;
	private Map<String,String> optionMap;
	private Map<String,String> optionLabel;
	private String questionType;
	private Long parentQuestionId;
	private JSONArray selectedOption;
	private Map<String,String> parentOptionLabelMap;
	private Long subQuestionId;
	private String commonIdentifier;
	private String chartTitle;
}
