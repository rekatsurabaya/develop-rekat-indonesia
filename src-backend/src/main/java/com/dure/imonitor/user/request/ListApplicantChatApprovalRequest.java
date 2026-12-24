package com.dure.imonitor.user.request;

import java.util.List;

import com.dure.imonitor.core.constants.Constants;

import lombok.Data;

@Data	
public class ListApplicantChatApprovalRequest {

	private Long userId;
	private String communityId;
	private Boolean forumChatApproval;
    private List<String> roleType = Constants.APPLICANT_ROLE_TYPE;

	
}
