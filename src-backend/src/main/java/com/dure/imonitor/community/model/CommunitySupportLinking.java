package com.dure.imonitor.community.model;


import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_support")
public class CommunitySupportLinking extends BaseDocument{

	@Transient
	public static final String SEQUENCE_NAME = "communitysupport_sequence";

	@Id
	@Indexed(unique = true)
	private Long id;
	
	private String communityId;
	
	private Long supportId;
	
	private String supportName;
	
	private String supportDescription;
		
	
	public CommunitySupportLinking() {}


	public CommunitySupportLinking(Long id, String communityId, Long supportId, String supportName,
			String supportDescription) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.supportId = supportId;
		this.supportName = supportName;
		this.supportDescription = supportDescription;
	}
	
	
}
