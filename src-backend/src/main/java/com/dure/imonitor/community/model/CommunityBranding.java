package com.dure.imonitor.community.model;


import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import com.dure.imonitor.community.pojo.BrandingDetails;
import com.dure.imonitor.core.dto.BaseDocument;

import jakarta.persistence.Transient;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
@Document(collection = "community_branding")
public class CommunityBranding  extends BaseDocument {



	private static final long serialVersionUID = 1L;

	@Transient
    public static final String SEQUENCE_NAME = "communitybranding_sequence";
	
	@Id
	@Indexed(unique = true)
	private Long id;
	@Indexed
	private String communityId;
	private List<BrandingDetails> brandingDetails;
	private Boolean isLogoVisible = Boolean.TRUE;
	private LocalDateTime lastSync;

	
	
	
	
	public CommunityBranding() {
		
	}
	public CommunityBranding(Long id, String communityId, List<BrandingDetails> brandingDetails, Boolean isLogoVisible,LocalDateTime lastSync) {
		super();
		this.id = id;
		this.communityId = communityId;
		this.brandingDetails = brandingDetails;
		this.isLogoVisible = isLogoVisible;
		this.lastSync = lastSync;
		
	}
	
	
	
}