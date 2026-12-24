package com.dure.imonitor.cases.response;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatusDetails;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetWorkflowCommunityCaseStatusResponse {

	private Integer caseStatusId;
	private String caseStatus;
	private List<CaseStatusDetails> caseStatusList;

}
