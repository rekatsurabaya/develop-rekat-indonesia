package com.dure.imonitor.globaldiscussionforum.request;

import java.util.List;
import java.util.Set;

import lombok.Data;

@Data
public class GetGlobalForumPostRequest {

	private String communityId;
	private Long languageId ;
	private Long globalForumId;
	private Boolean isactive;
	private Long userId;
	private String searchKeyword;
	private Integer limitFrom;
	private Integer limitTo;
	private List<Long> tagsToSearch;
	private Boolean myFeed = Boolean.FALSE;
	private Set<Long> reportedUser;
}
