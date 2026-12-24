package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatusDetails;

import lombok.Data;

@Data
public class AddWorkflowCommunityCaseStatusRequest {

	private String communityId;
	
	private Integer caseStatusId;
	
	private String caseStatus;

	List<CaseStatusDetails> caseStatusDetailsList;

}
