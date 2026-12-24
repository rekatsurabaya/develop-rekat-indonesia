package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class QuestionIdOptionMapServiceWise {
	private List<Long> questionIds;
	private List<String> optionMap;
	private List<Integer> selectedOptionCount;
}
