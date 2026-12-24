package com.dure.imonitor.community.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "community_regimen_linking")
@NoArgsConstructor
@AllArgsConstructor 
public class CommunityRegimenLinking extends BaseDocument{

	@Transient
    public static final String SEQUENCE_NAME = "communityregimenlinking_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;

	private String communityId;
	
	private Long regimenId;
	
	private String regimenName;
	
	private Boolean isactive = Boolean.TRUE;

	private Boolean isLocked;
	
}