package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class LikeDisLikeCommentRequest {
	private Long commentId;
	private String communityId;
	private Long userId;
	private String userName;
	private Boolean isLike;

}
