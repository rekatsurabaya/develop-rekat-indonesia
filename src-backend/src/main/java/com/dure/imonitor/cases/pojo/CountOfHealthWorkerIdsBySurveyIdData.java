package com.dure.imonitor.cases.pojo;

import java.util.List;

import lombok.Data;

@Data
public class CountOfHealthWorkerIdsBySurveyIdData {
	private Long healthWorkerId;
	private String healthWorkerName;
	private String healthWorkerEmail;
	private List<CountOfHealthWorkerIdsBySurveyId> countOfHealthWorkerIdsBySurveyId;
	private Long lastSubmittedSurveyId;
}
