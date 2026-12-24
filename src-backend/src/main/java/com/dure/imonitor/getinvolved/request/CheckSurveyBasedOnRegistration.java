package com.dure.imonitor.getinvolved.request;

import lombok.Data;

@Data
public class CheckSurveyBasedOnRegistration {
	
	private Long id;
    private String communityId;	
    private Long userId;
    private Long languageId;
    
    
    //Index user Addon Request
   
    private Long indexUserId;
    
    //Validate Index User
    private String tbNumber;
    

}
