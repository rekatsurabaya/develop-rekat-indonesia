package com.dure.imonitor.nearme.request;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class GetResourceDataRequest {
	
	@NotNull
	private String communityId;
	
	private Long id;
	
	private String type;
	
	private Long userId;

	// For bookmarking
    private Long resourceId;    // Resource to bookmark/unbookmark
    private Boolean bookmark; 
}
