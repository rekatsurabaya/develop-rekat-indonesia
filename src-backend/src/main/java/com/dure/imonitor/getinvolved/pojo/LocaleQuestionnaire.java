package com.dure.imonitor.getinvolved.pojo;

import java.util.List;

import com.dure.imonitor.getinvolved.request.QuestionnaireRequest;

import lombok.Data;

@Data
public class LocaleQuestionnaire {

	private Long languageId;
	private List<QuestionnaireRequest> questionnaire;
}
