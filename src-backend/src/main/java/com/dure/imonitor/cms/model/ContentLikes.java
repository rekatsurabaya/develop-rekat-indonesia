package com.dure.imonitor.cms.model;

import java.util.Date;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;


@Data
@ToString
@Document(collection = "cms_likes")
public class ContentLikes {

	
	@Transient
    public static final String SEQUENCE_NAME = "contentlikes_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long contentId;
	
	private String contentName;
	
	private Long userId;
	
	private String userName;
		
	private String profileLink;
	
	private Integer languageId;
		
	private Date lastModifiedAt;
	
	private Boolean isActive=Boolean.TRUE;

	public ContentLikes(Long id, String communityId, Long contentId,String contentName, Long userId, String userName, String profileLink,Integer languageId,
			Date lastModifiedAt, Boolean isActive) {
		this.id = id;
		this.communityId = communityId;
		this.contentId = contentId;
		this.contentName = contentName;
		this.userId = userId;
		this.userName = userName;
		this.profileLink = profileLink;
		this.languageId = languageId;
		this.lastModifiedAt = lastModifiedAt;
		this.isActive=isActive;
	}
	
}
