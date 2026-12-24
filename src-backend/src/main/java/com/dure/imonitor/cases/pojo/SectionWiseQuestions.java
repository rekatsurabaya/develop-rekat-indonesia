package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class SectionWiseQuestions {
	private Long sectionId;
	private Long id;
	private List<QuestionResponse> questionResponse;
}
