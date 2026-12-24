package com.dure.imonitor.cases.pojo;

import java.util.List;
import java.util.Map;

import lombok.Data;
import net.sf.json.JSONArray;
@Data
public class CasesQuestionDependentDetails {
	private String questionName;
	private String inputType;
	private Map<String,String> options;
	private JSONArray selectedResponse;
	private List<CasesQuestionDependentDetails> casesQuestionDependentDetails;
	

}
