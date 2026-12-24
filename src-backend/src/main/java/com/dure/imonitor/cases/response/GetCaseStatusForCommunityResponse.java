package com.dure.imonitor.cases.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetCaseStatusForCommunityResponse {

	private Integer caseStatusId;
	private String caseStatus;

}
