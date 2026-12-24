package com.dure.imonitor.user.pojo;

import lombok.Data;

@Data
public class ForumApprovalDetails {

	private Long forumId;
	private String forumLabel;
	private Boolean forumChatApproval; // = Boolean.FALSE;
	private Long approvedBy;
	
	
	

	public ForumApprovalDetails(Long forumId2, String forumLabel2, Boolean false1) {
		// TODO Auto-generated constructor stub
	}




	public ForumApprovalDetails() {
		// TODO Auto-generated constructor stub
	}
	
}
