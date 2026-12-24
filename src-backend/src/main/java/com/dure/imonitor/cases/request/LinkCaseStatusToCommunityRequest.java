package com.dure.imonitor.cases.request;

import java.util.List;

import com.dure.imonitor.cases.pojo.CaseStatusDetails;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class LinkCaseStatusToCommunityRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

	List<CaseStatusDetails> caseStatusDetailsList;

}
