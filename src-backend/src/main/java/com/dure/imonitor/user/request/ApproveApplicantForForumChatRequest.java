package com.dure.imonitor.user.request;

import java.util.List;

import lombok.Data;

@Data
public class ApproveApplicantForForumChatRequest {

	private List<Long> userList;
	private Boolean forumChatApproval;
	private String communityId;
	private Long forumId;
	private Long approvedBy;

}
