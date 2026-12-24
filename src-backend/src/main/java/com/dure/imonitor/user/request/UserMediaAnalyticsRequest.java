package com.dure.imonitor.user.request;


import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data
public class UserMediaAnalyticsRequest {

	    
	    @NotEmpty
	    private String videoId;
	    @NotNull
	    private Long userId;
	    @NotEmpty
	    private String communityId;
	    @NotEmpty
	    private String VideoLink;
	 
	}

