package com.dure.imonitor.globaldiscussionforum.model;

import java.util.Date;
import java.util.List;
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
@Document(collection = "forum_post")
public class PostStructure extends BaseDocument {

	@Transient
	public static final String SEQUENCE_NAME = "global_forum_post_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;

	private Long globalForumId;

	@NotBlank
	@Size(max = 20)
	@Indexed
	private String communityId;

	private Long userId;

	private String userName;

	private Long languageId;

	private Boolean isactive;

	private String content;
	
	private String title;
	
	private List<Long> tags;
	
	private Set<String> communityUserLiked;
	
	private String avatar;
	private String country;
	private String imageVideo;
	
	private Set<String> reportedUsers;

	public PostStructure(Long id, Long globalForumId, String communityId, Long userId, String userName, Long languageId,
			Boolean isactive, String content, String title, List<Long> tags, String avatar, String country, String imageVideo, Date createdDate) {
		this.id = id;
		this.globalForumId = globalForumId;
		this.communityId = communityId;
		this.userId = userId;
		this.userName = userName;
		this.languageId = languageId;
		this.isactive = isactive;
		this.content = content;
		this.title = title;
		this.tags=tags;
		this.avatar = avatar;
		this.country = country;
		this.imageVideo = imageVideo;
		this.createdDate = createdDate;
		

	}

}
