package com.dure.imonitor.cases.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetCaseStatusForCommunityRequest {

	@NotEmpty(message = "CommunityId cannot be blank")
	private String communityId;

}
