package com.dure.imonitor.globaldiscussionforum.request;

import java.util.Set;

import lombok.Data;

@Data
public class GetGlobalForumCommentsRequest {

	private Long globalForumPostId;
	
	private String communityId;
	
	private Long userId;
	
	private Long globalForumCommentId;
	
	private Integer limitFrom;
	
	private Integer limitTo;
	
	private Set<Long> reportedUser;
	
}
