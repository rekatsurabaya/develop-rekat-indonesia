package com.dure.imonitor.getinvolved.pojo;

import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class SurveyQuestionnaire {

	public static final String SEQUENCE_NAME = "survey_questionnaire_sequence";

	private Long id;
	private String title;
	private String description;
	private String question;
	private String type;
	private Map<String, String> optionMap;
	private Boolean isMandatory = Boolean.FALSE;
	private Boolean isActive = Boolean.TRUE;

}
