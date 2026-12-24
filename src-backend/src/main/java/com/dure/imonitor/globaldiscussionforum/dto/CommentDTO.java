package com.dure.imonitor.globaldiscussionforum.dto;

import java.util.Date;

import com.dure.imonitor.core.dto.BaseDTO;

import lombok.Data;

@Data
public class CommentDTO extends BaseDTO {

	private Long id;

	private Long globalForumPostId;

	private String communityId;

	private Long userId;

	private String userName;

	private Long languageId;

	private Boolean isactive;

	private String comment;

	private Long dependentCommentId;

	public CommentDTO(Long id, Long globalForumPostId, String communityId, Long userId, String userName,
			Long languageId, Boolean isactive, String comment, Long dependentCommentId, Date createdDate) {
		this.globalForumPostId = globalForumPostId;
		this.communityId = communityId;
		this.userId = userId;
		this.userName = userName;
		this.languageId = languageId;
		this.isactive = isactive;
		this.comment = comment;
		this.dependentCommentId = dependentCommentId;
		this.createdDate = createdDate;

	}

}
