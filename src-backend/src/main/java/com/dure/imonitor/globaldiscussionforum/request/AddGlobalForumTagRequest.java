package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class AddGlobalForumTagRequest {

	private Long id;
	private String communityId;
	private String title;

}
