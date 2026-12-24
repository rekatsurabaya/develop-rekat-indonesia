package com.dure.imonitor.cms.request;

import lombok.Data;

@Data
public class DeleteCommentForComponentRequest {

	private Long commentId;
	
	private String communityId;
	
	private Long contentId;
	
	private Integer languageId;
	
}
