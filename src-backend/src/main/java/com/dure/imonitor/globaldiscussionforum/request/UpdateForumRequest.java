package com.dure.imonitor.globaldiscussionforum.request;

import java.util.List;

import com.dure.imonitor.user.model.User;

import lombok.Data;

@Data
public class UpdateForumRequest {

	private Long id;
	private String communityId;
	private String forumName;
	private String label;
	private Long forumCreatedBy;
	private List<User> forumDiscussionGroupUsers;
	private Boolean isactive;
	private Integer languageId;
	private String forumDescription;
}