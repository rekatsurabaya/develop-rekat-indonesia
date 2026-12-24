package com.dure.imonitor.globaldiscussionforum.model;

import java.util.Date;
import java.util.Set;

import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
@Document(collection = "forum_comment")
public class CommentStructure extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "global_forum_comment_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private Long globalForumPostId;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	private Long userId;

	private String userName;

	private Long languageId;

	private Boolean isactive;

	private String comment;

	private String avatar;
	private String country;
	
	private Long dependentCommentId;
	
	private Set<String> reportedUsers;
	
	private Set<String> communityCommentLiked;

	public CommentStructure(Long id, Long globalForumPostId, String communityId, Long userId, String userName, Long languageId,
				Boolean isactive, String comment, Long dependantCommentId, String avatar, String country , Date createdDate) {
			this.id = id;
			this.globalForumPostId = globalForumPostId;
			this.communityId = communityId;
			this.userId = userId;
			this.userName = userName;
			this.languageId = languageId;
			this.isactive = isactive;
			this.comment = comment;
			this.dependentCommentId = dependantCommentId;
			this.avatar = avatar;
			this.country = country;
			this.createdDate = createdDate;
		}

}
