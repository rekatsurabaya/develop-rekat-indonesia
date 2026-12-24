package com.dure.imonitor.globaldiscussionforum.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetGlobalForumCommentsResponse {

	private Long id;

	private Long globalForumPostId;

	private String communityId;

	private Long userId;

	private String userName;

	private Long languageId;

	private Boolean isactive;

	private String comment;

	private Long dependentCommentId;

	private boolean hasComments;

	private Long commentsCount;

	private Boolean isLiked;

	private Integer likedCount;

	private String avatar;

	private String country;
}
