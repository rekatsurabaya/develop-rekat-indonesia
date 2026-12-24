package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class GetGlobalForumRequest {

	private String communityId;
	private Long languageId;
	private Boolean isactive;
}
