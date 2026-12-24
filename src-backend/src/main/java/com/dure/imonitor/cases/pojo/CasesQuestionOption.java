package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class CasesQuestionOption {
	private String questionName;
	private List<String> options;
}
