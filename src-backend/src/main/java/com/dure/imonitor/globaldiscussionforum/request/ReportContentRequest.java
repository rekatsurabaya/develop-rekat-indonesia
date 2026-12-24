package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class ReportContentRequest {
	private Long userId;
	private Long reportedUserId;
	private String communityId;
	private Long globalForumPostId;
	private Long globalForumCommentId;
}
