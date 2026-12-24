package com.dure.imonitor.globaldiscussionforum.request;

import lombok.Data;

@Data
public class LikeDisLikeRequest {
	private Long forumPostId;
	private String communityId;
	private Long userId;
	private String userName;
	private Boolean isLike;
}
