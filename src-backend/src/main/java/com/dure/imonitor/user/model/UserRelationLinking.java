package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document(collection = "user_relation_linking")
public class UserRelationLinking {

	@Transient
    public static final String SEQUENCE_NAME = "userrelationlinking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long parentUserId;
		
	private String parentSocialUID;
	
	private Long childUserId;
	
	private String childSocialUID;
	
	private String relation;
	
	private Boolean isActive = Boolean.TRUE;


	public UserRelationLinking(Long id, String communityId, Long parentUserId, String parentSocialUID, Long childUserId, String childSocialUID, String relation,
			Boolean isActive) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.parentUserId = parentUserId;
		this.parentSocialUID = parentSocialUID;
		this.childUserId = childUserId;
		this.childSocialUID = childSocialUID;
		this.relation = relation;
		this.isActive = isActive;
	}
}
