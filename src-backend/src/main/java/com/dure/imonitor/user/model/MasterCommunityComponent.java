package com.dure.imonitor.user.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;
import com.dure.imonitor.user.pojo.ComponentList;

import jakarta.persistence.Transient;
import lombok.Data;

@Data
@Document (collection = "master_communityComponent")
public class MasterCommunityComponent extends BaseDocument {

	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "communitycomponent_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private Double version;
	
	private String communityId;
	
	private ComponentList componentList;

	public MasterCommunityComponent(Long id, Double version, String communityId, ComponentList componentList) {
		this.id = id;
		this.version = version;
		this.communityId = communityId;
		this.componentList = componentList;
	}
	public MasterCommunityComponent() {
		
	}

	
}

