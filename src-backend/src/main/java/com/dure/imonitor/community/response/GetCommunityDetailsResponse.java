package com.dure.imonitor.community.response;

import java.util.Date;
import java.util.List;

import lombok.Data;

@Data
public class GetCommunityDetailsResponse {
	
	  private String communityId;
	  
	    private String name;
	    
	    private String email;
	    
	    private List<String> locations;
	    
	    private Boolean isActive;
	    
	    private Date createdDate;

}
