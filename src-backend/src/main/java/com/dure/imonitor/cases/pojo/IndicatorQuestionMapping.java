package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndicatorQuestionMapping {
	private Long indicatorId;
	private String indicatorName;
	private List<IndicatorQuestions> indicatorQuestionList;
	private Boolean isActive = Boolean.TRUE;
}
