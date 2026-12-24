package com.dure.imonitor.user.response;

import java.util.List;

import com.dure.imonitor.user.pojo.ResponseForumList;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ListApplicantChatApprovalResponse {

	private String communityId;
	private Boolean forumChatApproval;
	private List<ResponseForumList> responseForumList;
	
}
