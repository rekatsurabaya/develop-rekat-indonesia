package com.dure.imonitor.user.pojo;

import java.util.List;

import lombok.Data;

@Data
public class ResponseForumList {



	private Long forumId;
	private String forumLabel;
	private List<ResponsePendingForumUserList> userList;
	
	
	public ResponseForumList(Long id, String label, List<ResponsePendingForumUserList> pendingUserList) {
		// TODO Auto-generated constructor stub
	}
}
