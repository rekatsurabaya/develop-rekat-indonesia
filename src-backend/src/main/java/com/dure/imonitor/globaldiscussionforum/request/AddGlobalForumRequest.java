package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class AddGlobalForumRequest {
	private Long id;
	private String communityId;
	private String forumName;
	private Long forumCreatedBy;
	private Boolean isactive;
	private Long languageId;
	private String label;
	private String forumDescription;
}
