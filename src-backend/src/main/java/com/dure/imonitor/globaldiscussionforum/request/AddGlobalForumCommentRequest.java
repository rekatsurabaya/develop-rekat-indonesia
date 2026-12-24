package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class AddGlobalForumCommentRequest {
	private Long globalForumPostId;
	private String communityId;
	private Long userId;
	private String userName;
	private Boolean isactive = Boolean.TRUE;
	private Long languageId;
	private String comment;
	private String avatar;
	private String country;
	private long dependentCommentId;
}
