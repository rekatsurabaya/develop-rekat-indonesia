package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class UserIndicatorQuestions {
	private Long questionId;
	private Long parentQuestionId;
	private Long subQuestionId;
	private List<String> selectedOptions;
	private Long languageId;
}
