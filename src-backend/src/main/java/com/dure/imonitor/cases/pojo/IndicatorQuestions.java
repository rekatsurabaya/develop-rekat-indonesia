package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndicatorQuestions {
	private Long questionId;
	private Long parentQuestionId;
	private Long subQuestionId;
	private List<String> selectedOptions;
	private Long languageId;
	
	
}
