package com.dure.imonitor.community.model;

import java.util.List;

import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.Region;

import jakarta.persistence.Id;
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Document(collection = "community_region")
@AllArgsConstructor
@NoArgsConstructor
public class CommunityRegion {
	
	@Transient
    public static final String SEQUENCE_NAME = "communityregion_sequence";
	
	@Id
	private Long id;

	private String communityId;
	
	private Long languageId;
	
	private List<Region> regionList;
	
	private Boolean isactive = Boolean.TRUE;
}
