package com.dure.imonitor.community.model;

import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.persistence.Id;
import lombok.Data;

@Data
@Document(collection = "community_dashboard_MFA")
public class CommunityDashboardMFA {
	
	@Id
	private Long id;
	
	private String communityId;
	
	private Boolean isDashboardMFA;

}
