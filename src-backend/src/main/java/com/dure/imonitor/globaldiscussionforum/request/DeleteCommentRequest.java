package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class DeleteCommentRequest {
	private Long userId;
	private Long commentId;
	private String communityId;

}
