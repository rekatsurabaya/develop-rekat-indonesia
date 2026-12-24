package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetWorkflowCommunityCaseStatusRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;
	
	@NotNull(message = "CaseStatusId cannot be null")
	private Integer caseStatusId;

}
