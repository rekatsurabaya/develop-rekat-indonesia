package com.dure.imonitor.cases.pojo;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

@Data
public class QuestionResponseAnalysis implements Serializable {

	private Long questionId;
	private String questionName;
	private List<String> response;
	private List<QuestionResponseAnalysis> dependentQuestionResponse;

}
