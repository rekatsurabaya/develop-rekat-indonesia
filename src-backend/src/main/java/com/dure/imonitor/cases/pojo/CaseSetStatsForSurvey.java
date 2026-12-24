package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaseSetStatsForSurvey {

	private Long surveyId;
	private String surveyName;
	private List<CaseSetSurveySubmission> submissions;
	private Long totalCount;

}
