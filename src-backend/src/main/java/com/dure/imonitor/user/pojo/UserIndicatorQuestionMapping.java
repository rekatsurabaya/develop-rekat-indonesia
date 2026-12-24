package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class UserIndicatorQuestionMapping {
	private Long indicatorId;
	private String indicatorName;
	private List<UserIndicatorQuestions> indicatorQuestionList;
}
