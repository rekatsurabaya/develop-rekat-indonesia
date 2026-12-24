package com.dure.imonitor.user.request;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class GetRegAdminByCommunityRequest {
	
	    @NotEmpty(message = "CommunityId cannot be blank")
	    private String communityId;
	   	    	    	    
		private Boolean limitToApply = false;
		
		private Integer limitFrom;
		
		private Integer limitTo;		

}