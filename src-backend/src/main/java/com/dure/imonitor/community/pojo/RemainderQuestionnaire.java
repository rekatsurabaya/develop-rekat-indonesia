package com.dure.imonitor.community.pojo;

import lombok.Data;

@Data
public class RemainderQuestionnaire {
	private String remainderQuestionnaireType;
	private Long surveyId;
	private Long sectionId;
	private Long serviceId;
}
