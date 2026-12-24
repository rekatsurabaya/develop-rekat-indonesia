package com.dure.imonitor.cases.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CaseSetSurveySubmission {

	private Long submissionTypeId;
	private String submissionType;
	private Long totalCount;

}
