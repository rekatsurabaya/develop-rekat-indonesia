package com.dure.imonitor.cms.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "cms_actions")
public class ContentActions {

	
	@Transient
    public static final String SEQUENCE_NAME = "contentactions_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private Long contentId;

	private String componentName;

	private String communityId;
	
	private Long totalViews;
	
	private Long totalLikes;
	
	private Long totalComments;
	
	private Integer languageId;
	
	private Boolean isLiked = Boolean.FALSE;

	public ContentActions(Long id, Long contentId,String componentName, String communityId,Long totalViews,Integer languageId,
			Boolean isLiked) {
		this.id = id;
		this.contentId = contentId;
		this.componentName = componentName;
		this.communityId = communityId;
		this.totalViews = totalViews;
		this.languageId = languageId;
		this.isLiked = isLiked;
	}
	
	public ContentActions(Long id, Long contentId,String componentName, String communityId,Long totalViews,Integer languageId) {
		this.id = id;
		this.contentId = contentId;
		this.componentName = componentName;
		this.communityId = communityId;
		this.totalViews = totalViews;
		this.languageId = languageId;
		
	}

	public ContentActions() {
	}
	
	


}
